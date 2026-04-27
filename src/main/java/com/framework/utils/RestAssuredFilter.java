package com.framework.utils;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.Map;

public class RestAssuredFilter implements Filter {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Response filter(
            FilterableRequestSpecification req,
            FilterableResponseSpecification res,
            FilterContext ctx) {

        long start = System.currentTimeMillis();

        // ===== REQUEST =====
        APIContext.setMethod(req.getMethod());
        APIContext.setUrl(req.getURI());

        Map<String, String> headersMap = new HashMap<>();
        req.getHeaders().forEach(h -> headersMap.put(h.getName(), String.valueOf(h.getValue())));
        APIContext.setHeaders(headersMap);

        String requestBody = req.getBody() != null ? formatJson(req.getBody().toString()) : "N/A";
        APIContext.setRequestBody(maskSensitive(requestBody));

        // ===== EXECUTE =====
        Response response = ctx.next(req, res);

        long time = System.currentTimeMillis() - start;

        APIContext.setResponseTime(time);

        // ===== RESPONSE ===== 
        String responseBody = formatJson(response.getBody().asString());

        APIContext.setResponseBody(
                maskSensitive(responseBody) + "\n\n⏱ Response Time: " + time + " ms"
        );

        APIContext.setStatusCode(String.valueOf(response.getStatusCode()));

        return response;
    }

    // ===== JSON FORMAT =====
    private String formatJson(String json) {
        try {
            JsonNode node = mapper.readTree(json);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (Exception e) {
            return json;
        }
    }

    // ===== MASKING =====
    private String maskSensitive(String json) {

        return json
                // .replaceAll("(?i)\"password\"\\s*:\\s*\".*?\"", "\"password\":\"****\"")
                .replaceAll("(?i)\"token\"\\s*:\\s*\".*?\"", "\"token\":\"****\"");
    }


}