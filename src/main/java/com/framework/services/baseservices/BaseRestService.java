package com.framework.services.baseservices;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.JsonGenerator.Feature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.framework.auth.TokenManager;
import com.framework.utils.FrameworkLogger;
import com.framework.utils.JsonReader;
import com.framework.utils.RestAssuredFilter;

import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.kjetland.jackson.jsonSchema.JsonSchemaGenerator;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

import java.io.IOException;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import org.testng.Assert;

public class BaseRestService extends BaseWebService {

    // ================= BASE REQUEST (🔥 ADDED) =================
    protected RequestSpecification baseRequest() {

        return given()
                .filter(new RestAssuredFilter())
                .relaxedHTTPSValidation()
                .header("Authorization", "Bearer " + TokenManager.getToken());
    }

    // ================= RESPONSE CAPTURE =================
    public void captureResponseToFile(String responseString) {

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.enable(Feature.WRITE_BIGDECIMAL_AS_PLAIN);

        try {
            JSONObject jsonObject = (JSONObject) new JSONParser().parse(responseString);

            objectMapper.registerModule(
                    new SimpleModule("CustomSerializerModule", Version.unknownVersion())
                            .addSerializer(Double.class, new CustomSerializer()));

            responseString = objectMapper.writeValueAsString(jsonObject);

        } catch (ParseException | JsonProcessingException e) {
            FrameworkLogger.debug("Exception while processing response: " + e.getMessage());
        }

        FrameworkLogger.insertFileToReport(responseString.getBytes(), "JSON");
    }

    // ================= SCHEMA VALIDATION =================
    public void validateAgainstSchema(Response response, Class<?> responseData) {
        this.response = response;
        String schema = generateSchema(responseData);
        validateAgainstSchema(response, schema);
    }

    public void validateAgainstSchema(Response response, String schema) {
        this.response = response;
        validateAgainstSchema(schema);
    }

    public void validateAgainstSchema(Class<?> responseData) {
        String schema = generateSchema(responseData);
        validateAgainstSchema(this.response, schema);
    }

    public void validateAgainstSchema(String schemaText) {

        assertResponseNotNull();

        JsonNode responseJson;
        JsonNode schemaJson;

        try {
            responseJson = JsonLoader.fromString(response.getBody().asString());
            schemaJson = JsonLoader.fromString(schemaText);
        } catch (IOException e) {
            throw new RuntimeException("Error parsing JSON: " + e.getMessage());
        }

        FrameworkLogger.info("========== SCHEMA VALIDATION ==========");
        FrameworkLogger.info("Response: " + responseJson.toPrettyString());
        FrameworkLogger.info("Schema: " + schemaJson.toPrettyString());
        FrameworkLogger.info("======================================");

        try {
            boolean isValid = JsonReader.matchesWithSchema(responseJson, schemaJson);
            Assert.assertTrue(isValid, "Schema validation failed for " + getClass().getSimpleName());
        } catch (ProcessingException e) {
            throw new RuntimeException("Schema processing error: " + e.getMessage());
        }

        FrameworkLogger.info("Schema validation passed for " + getClass().getSimpleName());
    }

    // ================= SCHEMA GENERATOR =================
    public String generateSchema(Class<?> responseData) {

        ObjectMapper mapper = new ObjectMapper();
        JsonSchemaGenerator generator = new JsonSchemaGenerator(mapper);

        JsonNode schema = generator.generateJsonSchema(responseData);

        try {
            schema = mapper.readTree(schema.toString());
            allowAdditionalPropertiesRecursive((com.fasterxml.jackson.databind.node.ObjectNode) schema);
        } catch (JsonProcessingException e) {
            FrameworkLogger.error("Schema modification error: " + e.getMessage());
        }

        FrameworkLogger.insertFileToReport(schema.toPrettyString().getBytes(), "JSON");

        return schema.toString();
    }

    // ================= RECURSIVE FIX =================
    private void allowAdditionalPropertiesRecursive(
            com.fasterxml.jackson.databind.node.ObjectNode node) {

        node.put("additionalProperties", true);

        JsonNode properties = node.get("properties");

        if (properties != null && properties.isObject()) {
            properties.fields().forEachRemaining(entry -> {

                JsonNode propNode = entry.getValue();

                if (propNode.isObject()) {

                    var obj = (com.fasterxml.jackson.databind.node.ObjectNode) propNode;

                    JsonNode ref = obj.get("$ref");

                    if (ref != null && ref.asText().contains("Object")) {

                        obj.remove("$ref");

                        var anyOf = obj.arrayNode();

                        var objType = obj.objectNode();
                        objType.put("type", "object");

                        var nullType = obj.objectNode();
                        nullType.put("type", "null");

                        anyOf.add(objType);
                        anyOf.add(nullType);

                        obj.set("anyOf", anyOf);
                    }

                    allowAdditionalPropertiesRecursive(obj);
                }
            });
        }

        JsonNode definitions = node.get("definitions");

        if (definitions != null && definitions.isObject()) {
            definitions.fields().forEachRemaining(entry -> {

                JsonNode defNode = entry.getValue();

                if (defNode.isObject()) {
                    allowAdditionalPropertiesRecursive(
                            (com.fasterxml.jackson.databind.node.ObjectNode) defNode);
                }
            });
        }
    }

    // ================= CUSTOM SERIALIZER =================
    public static class CustomSerializer extends JsonSerializer<Double> {

        @Override
        public void serialize(Double value, JsonGenerator gen, SerializerProvider serializers)
                throws IOException {

            if (value == null) {
                gen.writeNull();
            } else {
                gen.writeString(String.format("%.2f", value));
            }
        }
    }
}