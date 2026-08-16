import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;

public class Server {

    public static void main(String[] args) throws Exception {
        ResourceBundle bundle = ResourceBundle.getBundle("messages", new Locale("uz"));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // --- index.html xizmat qilish ---
        server.createContext("/", exchange -> {
            Path path = Paths.get("web/index.html");
            byte[] bytes = Files.readAllBytes(path);
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        // --- /api/stats ---
        server.createContext("/api/stats", exchange -> {
            String json = "{\"count\":" + bundle.keySet().size() + "}";
            sendJson(exchange, json);
        });

        // --- /api/translate ---
        server.createContext("/api/translate", exchange -> {
            Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
            String word = params.getOrDefault("word", "").trim();
            String lang = params.getOrDefault("lang", "uz").trim();

            String foundKey = null;
            String foundValue = null;

            if (lang.equals("uz")) {
                if (bundle.containsKey(word)) {
                    foundKey = word;
                    foundValue = bundle.getString(word);
                }
            } else {
                for (String key : bundle.keySet()) {
                    if (bundle.getString(key).equalsIgnoreCase(word)) {
                        foundKey = key;
                        foundValue = bundle.getString(key);
                        break;
                    }
                }
            }

            String json;
            if (foundKey != null) {
                json = "{\"found\":true,\"key\":\"" + escapeJson(foundKey) + "\",\"value\":\"" + escapeJson(foundValue) + "\"}";
            } else {
                json = "{\"found\":false}";
            }
            sendJson(exchange, json);
        });

        // --- /api/words ---
        server.createContext("/api/words", exchange -> {
            Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
            String letter = params.getOrDefault("letter", "").toUpperCase();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            for (String key : bundle.keySet()) {
                if (key.toUpperCase().startsWith(letter)) {
                    if (!first) json.append(",");
                    json.append("{\"key\":\"").append(escapeJson(key))
                            .append("\",\"value\":\"").append(escapeJson(bundle.getString(key))).append("\"}");
                    first = false;
                }
            }
            json.append("]");
            sendJson(exchange, json.toString());
        });

        System.out.println("Server ishga tushdi: http://localhost:8080");
        server.start();
    }

    // ==================== Yordamchi metodlar ====================
    // (main'dan tashqarida, klass ichida — faqat bittadan!)

    static void sendJson(HttpExchange exchange, String json) throws IOException {
        byte[] bytes = json.getBytes("UTF-8");
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null) return params;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    String key = java.net.URLDecoder.decode(kv[0], "UTF-8");
                    String value = java.net.URLDecoder.decode(kv[1], "UTF-8");
                    params.put(key, value);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return params;
    }

    static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}