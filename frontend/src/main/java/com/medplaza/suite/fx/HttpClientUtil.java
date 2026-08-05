package com.medplaza.suite.fx;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.hc.client5.http.classic.methods.*;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Low-level HTTP utility wrapping Apache HttpClient 5.
 * Automatically injects the JWT bearer token from SessionManager
 * on every request.
 */
public class HttpClientUtil {

    private static final CloseableHttpClient httpClient = HttpClients.createDefault();
    // JavaTimeModule is required so LocalDate (e.g. dateOfBirth) serialises
    // as "2000-01-15" (not a broken JSON object) when sending to the backend.
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    // ── Helper ────────────────────────────────────────────────────────────────

    private static void applyAuthHeader(HttpUriRequestBase request) {
        String token = SessionManager.getInstance().getToken();
        if (token != null && !token.isEmpty()) {
            request.setHeader("Authorization", "Bearer " + token);
        }
    }

    private static Map<String, Object> parseResponse(CloseableHttpResponse response)
            throws IOException, ParseException {
        String body = EntityUtils.toString(response.getEntity());
        if (body == null || body.isBlank()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("success", response.getCode() < 300);
            return empty;
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(body, Map.class);
            if (response.getCode() >= 400) parsed.put("httpStatus", response.getCode());
            return parsed;
        } catch (Exception ex) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("success", response.getCode() < 300);
            fallback.put("raw", body);
            return fallback;
        }
    }

    // ── POST ──────────────────────────────────────────────────────────────────

    public static Map<String, Object> postJson(String url, Object requestBody)
            throws IOException, ParseException {
        HttpPost request = new HttpPost(url);
        request.setEntity(new StringEntity(
                objectMapper.writeValueAsString(requestBody), ContentType.APPLICATION_JSON));
        request.setHeader("Accept", "application/json");
        applyAuthHeader(request);

        try (CloseableHttpResponse resp = httpClient.execute(request)) {
            return parseResponse(resp);
        }
    }

    // ── GET ───────────────────────────────────────────────────────────────────

    public static Map<String, Object> getJson(String url)
            throws IOException, ParseException {
        HttpGet request = new HttpGet(url);
        request.setHeader("Accept", "application/json");
        applyAuthHeader(request);

        try (CloseableHttpResponse resp = httpClient.execute(request)) {
            return parseResponse(resp);
        }
    }

    // ── PUT ───────────────────────────────────────────────────────────────────

    public static Map<String, Object> putJson(String url, Object requestBody)
            throws IOException, ParseException {
        HttpPut request = new HttpPut(url);
        request.setEntity(new StringEntity(
                objectMapper.writeValueAsString(requestBody), ContentType.APPLICATION_JSON));
        request.setHeader("Accept", "application/json");
        request.setHeader("Content-type", "application/json");
        applyAuthHeader(request);

        try (CloseableHttpResponse resp = httpClient.execute(request)) {
            return parseResponse(resp);
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public static Map<String, Object> deleteJson(String url)
            throws IOException, ParseException {
        HttpDelete request = new HttpDelete(url);
        request.setHeader("Accept", "application/json");
        applyAuthHeader(request);

        try (CloseableHttpResponse resp = httpClient.execute(request)) {
            return parseResponse(resp);
        }
    }
}
