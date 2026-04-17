package com.pacman.server;

import com.pacman.generator.JSONGenerator;
import com.pacman.generator.Maze;
import com.pacman.generator.MazeGenerator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class ApiServer {

    public static void main(String[] args) throws Exception {
        int port = getPort();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Healthcheck (pratique Render)
        server.createContext("/health", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                send(exchange, 405, "Method Not Allowed");
                return;
            }
            sendJson(exchange, 200, "{\"status\":\"ok\"}");
        });

        // Endpoint principal
        server.createContext("/maze", ApiServer::handleMaze);

        server.setExecutor(null); // default executor
        System.out.println("Server started on port " + port);
        server.start();
    }

    private static void handleMaze(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            send(exchange, 405, "Method Not Allowed");
            return;
        }

        try {
            Map<String, String> q = parseQuery(exchange.getRequestURI());

            int width = parseIntOrDefault(q.get("width"), 14)/2;
            int height = parseIntOrDefault(q.get("height"), 15)/2;

            // Garde-fous simples (évite les valeurs absurdes)
            if (width < 5 || width > 200 || height < 5 || height > 200) {
                sendJson(exchange, 400, "{\"error\":\"width/height out of range\"}");
                return;
            }

            // ---- ADAPTER : ici on branche le coeur métier actuel ----
            // Adapte le nom exact de votre classe générateur :
            MazeGenerator generator = new MazeGenerator(new Maze(width,height),42);

            JSONGenerator jsonGenerator = new JSONGenerator(generator);
            String json = jsonGenerator.generateJSONFile();

            sendJson(exchange, 200, json);

        } catch (Exception e) {
            String msg = e.getMessage() == null ? "Internal error" : e.getMessage().replace("\"", "'");
            sendJson(exchange, 500, "{\"error\":\"" + msg + "\"}");
        }
    }

    private static int getPort() {
        // Render fournit PORT
        String env = System.getenv("PORT");
        if (env != null && !env.isBlank()) {
            try { return Integer.parseInt(env); } catch (NumberFormatException ignored) {}
        }
        return 8080;
    }

    private static Map<String, String> parseQuery(URI uri) {
        Map<String, String> map = new HashMap<>();
        String raw = uri.getRawQuery();
        if (raw == null || raw.isBlank()) return map;

        for (String part : raw.split("&")) {
            int eq = part.indexOf('=');
            if (eq >= 0) {
                String k = decode(part.substring(0, eq));
                String v = decode(part.substring(eq + 1));
                map.put(k, v);
            } else {
                map.put(decode(part), "");
            }
        }
        return map;
    }

    private static String decode(String s) {
        // Pas besoin d’un decode URL complet pour vos paramètres simples, mais on gère au minimum + et %20
        return s.replace("+", " ").replace("%20", " ");
    }

    private static int parseIntOrDefault(String s, int def) {
        if (s == null || s.isBlank()) return def;
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return def; }
    }

    private static void send(HttpExchange exchange, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendJson(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        // CORS (optionnel, utile si plus tard vous avez une UI web)
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
