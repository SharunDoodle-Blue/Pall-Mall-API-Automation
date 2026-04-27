package com.framework.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class FailureAnalyzer {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static String analyze(String responseBody, String expectedMessage) {

        if (responseBody == null || responseBody.isEmpty()) {
            return "Empty response received";
        }

        try {
            JsonNode root = mapper.readTree(responseBody);

            if (root.has("message")) {

                JsonNode messageNode = root.get("message");

                String actualMessage;

               if (messageNode.isArray()) {

    StringBuilder combined = new StringBuilder();

    for (JsonNode node : messageNode) {
        combined.append(node.asText()).append(" | ");
    }

    actualMessage = combined.toString().trim();

    } else {    
     actualMessage = messageNode.asText();
        }
    return "<b>❌ ROOT CAUSE</b><br>" +
       "<b>Expected:</b> " + expectedMessage.trim() + "<br>" +
       "<b>Actual&nbsp;&nbsp;&nbsp;:</b> " + actualMessage.trim();        
    }

        } catch (Exception e) {
            return "Unable to parse response for root cause";
        }

        return "Unknown failure reason";
    }
}