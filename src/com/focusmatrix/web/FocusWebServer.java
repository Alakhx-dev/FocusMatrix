package com.focusmatrix.web;

import com.focusmatrix.servlet.SprintServlet;
import com.focusmatrix.servlet.TaskServlet;
import com.focusmatrix.servlet.TaskStatusServlet;
import com.focusmatrix.servlet.TimeLogServlet;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * FocusWebServer (Review 2: Embedded Servlet Container & Static Web Server)
 * Dispatches HTTP endpoints directly through standard Java HttpServlet subclasses
 * (TaskServlet, TaskStatusServlet, SprintServlet, TimeLogServlet).
 */
public class FocusWebServer {

    private static final int PORT = 8080;
    private static Path webRootDir;

    public static void main(String[] args) throws IOException {
        webRootDir = Paths.get(".").toAbsolutePath().normalize();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Register Standard Java Servlets via embedded Servlet Container Bridge
        try {
            server.createContext("/api/tasks", new ServletBridgeHandler(new TaskServlet()));
            server.createContext("/api/tasks/status", new ServletBridgeHandler(new TaskStatusServlet()));
            server.createContext("/api/sprint", new ServletBridgeHandler(new SprintServlet()));
            server.createContext("/api/timelogs", new ServletBridgeHandler(new TimeLogServlet()));
        } catch (ServletException e) {
            throw new IOException("Failed to initialize FocusMatrix Servlets", e);
        }

        // Static Web Resource Handler (Serves index.html, style.css, assets)
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        System.out.println("====================================================================");
        System.out.println("🚀 FocusMatrix Java Servlet Container Started Successfully!");
        System.out.println("🌐 URL: http://localhost:" + PORT);
        System.out.println("🧩 Servlets Loaded: TaskServlet, TaskStatusServlet, SprintServlet, TimeLogServlet");
        System.out.println("🗄️ Database: MySQL 8.0 (focusmatrix_db via JDBC DAOs)");
        System.out.println("====================================================================");
        server.start();
    }

    /**
     * Bridges JDK HttpExchange directly to javax.servlet.http.HttpServlet.service().
     */
    static class ServletBridgeHandler implements HttpHandler {
        private final HttpServlet servlet;

        ServletBridgeHandler(HttpServlet servlet) throws ServletException {
            this.servlet = servlet;
            this.servlet.init();
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            HttpServletRequest req = new ExchangeServletRequest(exchange);
            ExchangeServletResponse resp = new ExchangeServletResponse();

            try {
                servlet.service(req, resp);
            } catch (Exception e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.setContentType("application/json");
                resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
                resp.getWriter().flush();
            }

            resp.writeTo(exchange);
        }
    }

    static class ExchangeServletRequest implements HttpServletRequest {
        private final HttpExchange exchange;
        private final Map<String, String[]> params;
        private final Map<String, Object> attributes = new HashMap<>();
        private final byte[] cachedBody;

        ExchangeServletRequest(HttpExchange exchange) throws IOException {
            this.exchange = exchange;
            this.params = parseQueryParams(exchange.getRequestURI().getRawQuery());
            try (InputStream is = exchange.getRequestBody();
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = is.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                this.cachedBody = baos.toByteArray();
            }
        }

        @Override public String getMethod() { return exchange.getRequestMethod(); }
        @Override public String getRequestURI() { return exchange.getRequestURI().getPath(); }
        @Override public String getQueryString() { return exchange.getRequestURI().getRawQuery(); }

        @Override
        public String getParameter(String name) {
            String[] values = params.get(name);
            return (values != null && values.length > 0) ? values[0] : null;
        }

        @Override public Map<String, String[]> getParameterMap() { return Collections.unmodifiableMap(params); }
        @Override public String getHeader(String name) { return exchange.getRequestHeaders().getFirst(name); }
        @Override public Enumeration<String> getHeaderNames() { return Collections.enumeration(exchange.getRequestHeaders().keySet()); }
        @Override public String getContentType() { return getHeader("Content-Type"); }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(new ByteArrayInputStream(cachedBody), StandardCharsets.UTF_8));
        }

        @Override public Object getAttribute(String name) { return attributes.get(name); }
        @Override public void setAttribute(String name, Object value) { attributes.put(name, value); }

        private static Map<String, String[]> parseQueryParams(String query) {
            Map<String, String[]> map = new HashMap<>();
            if (query == null || query.isEmpty()) return map;
            for (String pair : query.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                    String v = URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                    map.put(k, new String[]{v});
                }
            }
            return map;
        }
    }

    static class ExchangeServletResponse implements HttpServletResponse {
        private int status = SC_OK;
        private String contentType = "text/plain";
        private String encoding = "UTF-8";
        private final Map<String, String> headers = new LinkedHashMap<>();
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        private PrintWriter writer;

        @Override public void setStatus(int sc) { this.status = sc; }
        @Override public int getStatus() { return status; }
        @Override public void setContentType(String type) { this.contentType = type; }
        @Override public void setCharacterEncoding(String charset) { this.encoding = charset; }
        @Override public void setHeader(String name, String value) { headers.put(name, value); }

        @Override
        public PrintWriter getWriter() {
            if (writer == null) {
                writer = new PrintWriter(new OutputStreamWriter(buffer, StandardCharsets.UTF_8), true);
            }
            return writer;
        }

        @Override
        public OutputStream getOutputStream() {
            return buffer;
        }

        void writeTo(HttpExchange exchange) throws IOException {
            if (writer != null) {
                writer.flush();
            }
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                exchange.getResponseHeaders().set(entry.getKey(), entry.getValue());
            }
            exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=" + encoding);

            byte[] bytes = buffer.toByteArray();
            if (status == SC_NO_CONTENT) {
                exchange.sendResponseHeaders(status, -1);
                return;
            }
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    /**
     * Serves index.html, style.css, and client assets
     */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if ("/".equals(path) || path.isEmpty()) {
                path = "/index.html";
            }

            Path target = webRootDir.resolve(path.substring(1)).normalize();
            if (!Files.exists(target) || Files.isDirectory(target)) {
                target = webRootDir.resolve("index.html");
            }

            if (Files.exists(target)) {
                String mime = "text/html";
                if (path.endsWith(".css")) mime = "text/css";
                else if (path.endsWith(".js")) mime = "application/javascript";
                else if (path.endsWith(".png")) mime = "image/png";
                else if (path.endsWith(".svg")) mime = "image/svg+xml";

                byte[] data = Files.readAllBytes(target);
                exchange.getResponseHeaders().set("Content-Type", mime + "; charset=utf-8");
                exchange.sendResponseHeaders(200, data.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(data);
                }
            } else {
                exchange.sendResponseHeaders(404, -1);
            }
        }
    }
}
