package com.framework.utils;

import java.util.Map;

public class CurlUtil {

    public static String generateCurl() {

        StringBuilder curl = new StringBuilder();

        curl.append("curl -X ")
                .append(APIContext.getMethod())
                .append(" \\\n  \"")
                .append(APIContext.getUrl())
                .append("\"");

        Map<String, String> headers = APIContext.getHeaders();

        if (headers != null) {
            headers.forEach((k, v) -> {

                if (k.equalsIgnoreCase("Authorization")) {
                    v = "****";
                }

                curl.append(" \\\n  -H \"")
                        .append(k).append(": ").append(v)
                        .append("\"");
            });
        }

        if (APIContext.getRequestBody() != null) {
            curl.append(" \\\n  -d '")
                    .append(APIContext.getRequestBody().replace("'", "\\'"))
                    .append("'");
        }

        return curl.toString();
    }
}