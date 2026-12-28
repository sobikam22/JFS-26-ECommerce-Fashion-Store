package com.example.grades;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** REST API: POST /students (form-encoded id, name, mark) and GET /students/{id}. */
public final class StudentApi implements AutoCloseable {
    private static final int MAX_BODY_BYTES = 4096;
    private static final String BASE = "/students";

    private final StudentService service;
    private final HttpServer server;

    /** Binds to the loopback address only. Use port 0 for any free port. */
    public StudentApi(StudentService service, int port) throws IOException {
        this.service = service;
        this.server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        server.createContext(BASE, this::handle);
    }

    public void start() {
        server.start();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            if (BASE.equals(path)) {
                if ("POST".equals(method)) {
                    create(exchange);
                } else {
                    sendError(exchange, 405, "Method not allowed");
                }
            } else if (path.startsWith(BASE + "/")) {
                if ("GET".equals(method)) {
                    read(exchange, path.substring(BASE.length() + 1));
                } else {
                    sendError(exchange, 405, "Method not allowed");
                }
            } else {
                sendError(exchange, 404, "Not found");
            }
        }
    }

    private void create(HttpExchange exchange) throws IOException {
        byte[] body;
        try (InputStream in = exchange.getRequestBody()) {
            body = in.readNBytes(MAX_BODY_BYTES + 1);
        }
        if (body.length > MAX_BODY_BYTES) {
            sendError(exchange, 413, "Request body too large");
            return;
        }
        try {
            Map<String, String> form = parseForm(new String(body, StandardCharsets.UTF_8));
            int mark = Integer.parseInt(form.getOrDefault("mark", ""));
            Student student = service.register(form.get("id"), form.get("name"), mark);
            send(exchange, 201, toJson(student));
        } catch (NumberFormatException e) {
            sendError(exchange, 400, "Mark must be a whole number");
        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (DuplicateStudentException e) {
            sendError(exchange, 409, e.getMessage());
        }
    }

    private void read(HttpExchange exchange, String id) throws IOException {
        Optional<Student> student = service.find(id);
        if (student.isPresent()) {
            send(exchange, 200, toJson(student.get()));
        } else {
            sendError(exchange, 404, "Student not found");
        }
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> form = new HashMap<>();
        for (String pair : body.split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0) {
                form.put(decode(pair.substring(0, equals)), decode(pair.substring(equals + 1)));
            }
        }
        return form;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private String toJson(Student student) {
        return "{\"id\":" + quote(student.id())
                + ",\"name\":" + quote(student.name())
                + ",\"mark\":" + student.mark()
                + ",\"grade\":" + quote(service.gradeOf(student).name()) + "}";
    }

    private static String quote(String value) {
        StringBuilder json = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') {
                json.append('\\').append(c);
            } else if (c < ' ') {
                json.append(String.format("\\u%04x", (int) c));
            } else {
                json.append(c);
            }
        }
        return json.append('"').toString();
    }

    private static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        send(exchange, status, "{\"error\":" + quote(message) + "}");
    }

    private static void send(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
