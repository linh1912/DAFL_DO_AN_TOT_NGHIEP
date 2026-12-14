package vn.dafl.commons;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Helper goi API truc tiep bang java.net.http.HttpClient (Java 17)
 * Phuc vu kiem thu bao mat (401/403/404), chuan bi du lieu (API setup) va doi chieu E2E Sync.
 */
public class ApiHelper {

    public static class ApiResponse {
        public final int statusCode;
        public final String body;

        public ApiResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body != null ? body : "";
        }
    }

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public static String getApiBaseUrl() {
        String prop = System.getProperty("api.url");
        if (prop != null && !prop.trim().isEmpty()) {
            return prop.trim();
        }
        String env = System.getenv("API_URL");
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        return "http://localhost:5000";
    }

    public static ApiResponse request(String method, String path, String jsonBody, String bearerToken) {
        String url = path.startsWith("http") ? path : getApiBaseUrl() + path;
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");

        if (bearerToken != null && !bearerToken.isEmpty()) {
            builder.header("Authorization", "Bearer " + bearerToken);
        }

        HttpRequest.BodyPublisher bodyPub = jsonBody != null
                ? HttpRequest.BodyPublishers.ofString(jsonBody)
                : HttpRequest.BodyPublishers.noBody();

        switch (method.toUpperCase()) {
            case "GET":
                builder.GET();
                break;
            case "POST":
                builder.POST(bodyPub);
                break;
            case "PUT":
                builder.PUT(bodyPub);
                break;
            case "DELETE":
                builder.DELETE();
                break;
            default:
                builder.method(method.toUpperCase(), bodyPub);
        }

        try {
            HttpResponse<String> resp = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return new ApiResponse(resp.statusCode(), resp.body());
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return new ApiResponse(0, "CONNECTION_ERROR: " + e.getMessage());
        }
    }

    public static ApiResponse get(String path, String token) {
        return request("GET", path, null, token);
    }

    public static ApiResponse post(String path, String jsonBody, String token) {
        return request("POST", path, jsonBody, token);
    }

    public static ApiResponse put(String path, String jsonBody, String token) {
        return request("PUT", path, jsonBody, token);
    }

    public static ApiResponse delete(String path, String token) {
        return request("DELETE", path, null, token);
    }

    /** Dang nhap lay JWT token (tra ve null neu that bai). */
    public static String loginAndGetToken(String email, String password) {
        String payload = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", escapeJson(email), escapeJson(password));
        ApiResponse resp = post("/api/auth/login", payload, null);
        if (resp.statusCode >= 200 && resp.statusCode < 300) {
            return extractJsonString(resp.body, "token");
        }
        return null;
    }

    public static String loginAdminAndGetToken() {
        return loginAndGetToken(GlobalConstants.ADMIN_EMAIL, GlobalConstants.ADMIN_PASSWORD);
    }

    public static String loginDemoUserAndGetToken() {
        return loginAndGetToken(GlobalConstants.DEMO_EMAIL, GlobalConstants.DEMO_PASSWORD);
    }

    /** Trich xuat gia tri chuoi don gian tu JSON theo key. */
    public static String extractJsonString(String json, String key) {
        if (json == null) return null;
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    /** Trich xuat gia tri so nguyen tu JSON theo key. */
    public static Long extractJsonLong(String json, String key) {
        if (json == null) return null;
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)").matcher(json);
        return m.find() ? Long.parseLong(m.group(1)) : null;
    }

    public static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}

