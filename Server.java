import com.sun.net.httpserver.*;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Server {
    static String contentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "application/javascript; charset=utf-8";
        return "application/octet-stream";
    }

    static void send(HttpExchange ex, int code, String type, byte[] body) throws java.io.IOException {
        ex.getResponseHeaders().add("Content-Type", type);
        ex.sendResponseHeaders(code, body.length);
        ex.getResponseBody().write(body);
        ex.close();
    }

    public static void main(String[] args) throws Exception {
        int port = 8080;
        String envPort = System.getenv("PORT");
        if (envPort != null) port = Integer.parseInt(envPort);
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", ex -> {
            String path = ex.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            String name = path.substring(1);
            boolean allowed = name.matches("[A-Za-z0-9_-]+\\.(html|css|js)");
            Path file = Path.of(name);
            if (!allowed || !Files.exists(file)) {
                send(ex, 404, "text/plain; charset=utf-8", "Not found".getBytes(StandardCharsets.UTF_8));
                return;
            }
            send(ex, 200, contentType(name), Files.readAllBytes(file));
        });

        server.createContext("/api", ex -> {
            String q = ex.getRequestURI().getRawQuery();
            Map<String, String> p = new HashMap<>();
            if (q != null) {
                for (String kv : q.split("&")) {
                    String[] a = kv.split("=", 2);
                    p.put(a[0], a.length > 1 ? URLDecoder.decode(a[1], StandardCharsets.UTF_8) : "");
                }
            }
            String text = p.getOrDefault("text", "");
            boolean enc = !"decode".equals(p.get("mode"));
            String out;
            try {
                switch (p.getOrDefault("type", "morse")) {
                    case "caesar" -> {
                        int s = Integer.parseInt(p.getOrDefault("key", "3"));
                        out = Translator.caesar(text, enc ? s : -s);
                    }
                    case "vigenere" -> out = Translator.vigenere(text, p.getOrDefault("key", "KEY"), enc);
                    case "atbash" -> out = Translator.atbash(text);
                    case "crack" -> out = Translator.crack(text);
                    case "detect" -> out = Translator.detect(text);
                    default -> out = enc ? Translator.toMorse(text) : Translator.fromMorse(text);
                }
            } catch (Exception e) {
                out = "Error: check your key or input";
            }
            send(ex, 200, "text/plain; charset=utf-8", out.getBytes(StandardCharsets.UTF_8));
        });

        server.start();
        System.out.println("Open http://localhost:" + port);
    }
}