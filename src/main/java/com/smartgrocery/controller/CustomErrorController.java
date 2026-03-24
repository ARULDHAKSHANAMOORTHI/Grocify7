package com.smartgrocery.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/error")
public class CustomErrorController implements ErrorController {

    @RequestMapping
    public Object handleError(HttpServletRequest request) {
        String requestUri = (String) request.getAttribute("jakarta.servlet.error.request_uri");
        if (requestUri == null) {
            requestUri = request.getRequestURI();
        }

        // For API requests, return a JSON error response instead of redirecting to the login page
        if (requestUri != null && requestUri.startsWith("/api/")) {
            Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
            Throwable exception = (Throwable) request.getAttribute("jakarta.servlet.error.exception");

            HttpStatus status = (statusCode != null) ? HttpStatus.resolve(statusCode) : null;
            if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("status", status.value());
            body.put("error", status.getReasonPhrase());
            body.put("message", exception != null ? exception.getMessage() : "An unexpected error occurred");
            body.put("path", requestUri);

            return ResponseEntity.status(status).body(body);
        }

        // For web UI requests, redirect to login page as before
        return "redirect:/login";
    }
}
