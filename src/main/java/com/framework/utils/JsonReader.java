package com.framework.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchema;
import com.github.fge.jsonschema.main.JsonSchemaFactory;

public class JsonReader {
    private static final JsonSchemaFactory factory = JsonSchemaFactory.byDefault();

    public static boolean matchesWithSchema(JsonNode data, JsonNode schema) throws ProcessingException {
        JsonSchema jsonSchema = factory.getJsonSchema(schema);
        ProcessingReport report = jsonSchema.validate(data);
        
        if (!report.isSuccess()) {
            FrameworkLogger.error("Schema validation failed!");
            report.forEach(msg -> FrameworkLogger.error("Validation Error: " + msg.getMessage()));
        }
        
        return report.isSuccess();
    }
}
