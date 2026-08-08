package com.hireflow.controller;

import java.util.HashMap;
import java.util.Map;

public final class ResponseUtil {

    private ResponseUtil() {
    }

    public static Map<String, String> message(String message) {
        Map<String, String> body = new HashMap<>();
        body.put("message", message);
        return body;
    }
}
