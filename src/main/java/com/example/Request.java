package com.example;

import java.util.HashMap;
import java.util.Map;

public class Request {

    private String path;
    private String query;
    private Map<String, String> queryParams = new HashMap<>();

    public Request(String fullPath) {
        if (fullPath.contains("?")) {
            String[] parts = fullPath.split("\\?", 2);
            this.path = parts[0];
            this.query = parts[1];
            parseQueryParams(this.query);
        } else {
            this.path = fullPath;
            this.query = "";
        }
    }

    private void parseQueryParams(String query) {
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                queryParams.put(keyValue[0], keyValue[1]);
            } else if (keyValue.length == 1) {
                queryParams.put(keyValue[0], "");
            }
        }
    }

    public String getValues(String key) {
        return queryParams.getOrDefault(key, "");
    }

    public String getPath() {
        return path;
    }

    public String getQuery() {
        return query;
    }
}
