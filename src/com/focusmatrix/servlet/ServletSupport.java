package com.focusmatrix.servlet;

import com.focusmatrix.model.Task;
import com.focusmatrix.model.TimeLog;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Shared Servlet utility methods for CORS headers, JSON serialization,
 * and safe body/parameter parsing across all FocusMatrix Servlets.
 */
public final class ServletSupport {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ServletSupport() {}

    public static void applyCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    public static void sendJson(HttpServletResponse resp, int statusCode, String json) throws IOException {
        applyCorsHeaders(resp);
        resp.setStatus(statusCode);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(json);
        resp.getWriter().flush();
    }

    public static String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    public static Map<String, String> parseJsonOrForm(String body) {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.trim().isEmpty()) {
            return map;
        }
        String trimmed = body.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            String inner = trimmed.substring(1, trimmed.length() - 1);
            String[] pairs = inner.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            for (String pair : pairs) {
                String[] kv = pair.split(":", 2);
                if (kv.length == 2) {
                    String k = kv[0].trim().replace("\"", "");
                    String v = kv[1].trim();
                    if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
                        v = v.substring(1, v.length() - 1);
                    }
                    map.put(k, v);
                }
            }
        } else {
            String[] pairs = trimmed.split("&");
            for (String pair : pairs) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    map.put(
                        URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8)
                    );
                }
            }
        }
        return map;
    }

    public static int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static LocalDateTime parseDeadline(String raw) {
        LocalDateTime fallback = LocalDateTime.now().plusDays(2);
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try {
            String clean = raw.trim().replace("Z", "");
            if (clean.length() == 10) {
                clean += "T23:59:59";
            } else {
                clean = clean.replace(" ", "T");
            }
            return LocalDateTime.parse(clean);
        } catch (Exception e) {
            return fallback;
        }
    }

    public static String taskToJson(Task t) {
        return String.format(
            "{\"id\":%d,\"title\":\"%s\",\"desc\":\"%s\",\"deadline\":\"%s\",\"imp\":%d,\"urg\":%d,\"q\":\"%s\",\"sc\":%.1f,\"done\":%s}",
            t.getTaskId(),
            escapeJson(t.getTitle()),
            escapeJson(t.getDescription()),
            t.getDeadline() != null ? t.getDeadline().format(DTF) : "",
            t.getImportance(),
            t.getUrgency(),
            t.getQuadrant() != null ? t.getQuadrant().toLowerCase() : "q2",
            t.getPriorityScore(),
            "COMPLETED".equalsIgnoreCase(t.getStatus())
        );
    }

    public static String timeLogToJson(TimeLog l) {
        return String.format(
            "{\"logId\":%d,\"taskId\":%d,\"durationMinutes\":%d,\"sessionType\":\"%s\",\"startTime\":\"%s\"}",
            l.getLogId(),
            l.getTaskId(),
            l.getDurationMinutes(),
            escapeJson(l.getSessionType()),
            l.getStartTime() != null ? l.getStartTime().toString() : ""
        );
    }

    public static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
