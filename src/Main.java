import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/** Tiny web server: serves the page and runs the ciphers. No libraries needed. */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = 9090;
        String envPort = System.getenv("PORT");           // Render / Railway give us a port here
        if (envPort != null) port = Integer.parseInt(envPort);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", Main::servePage);
        server.createContext("/api/run", Main::runCipher);
        server.start();
        System.out.println("CipherLab running -> http://localhost:" + port);
    }

    private static void servePage(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (!path.equals("/") && !path.equals("/index.html")) {
            send(ex, 404, "text/plain", "Not found");
            return;
        }
        byte[] html = Files.readAllBytes(Paths.get("web", "index.html"));
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, html.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(html); }
    }

    private static void runCipher(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) {
            send(ex, 405, "text/plain", "POST only");
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> p = parse(body);
        String json;
        try {
            json = "{\"output\":\"" + escape(compute(p)) + "\"}";
        } catch (Exception e) {
            json = "{\"error\":\"" + escape(String.valueOf(e.getMessage())) + "\"}";
        }
        send(ex, 200, "application/json", json);
    }

    /** Decides which cipher and which mode to run. */
    static String compute(Map<String, String> p) {
        String cipher = p.getOrDefault("cipher", "");
        String mode = p.getOrDefault("mode", "encrypt");
        String text = p.getOrDefault("text", "");
        String key1 = p.getOrDefault("key1", "");
        String key2 = p.getOrDefault("key2", "");
        String variant = p.getOrDefault("variant", "26");
        int period = 5;
        try { period = Integer.parseInt(p.getOrDefault("period", "5")); } catch (NumberFormatException ignored) { }
        if (period < 1 || period > 100) throw new IllegalArgumentException("Period must be between 1 and 100");
        if (Util.clean(text).isEmpty() && !cipher.equals("bacon")) throw new IllegalArgumentException("Please enter some text");

        switch (cipher) {
            case "porta":
                if (mode.equals("attack")) return Porta.attack(text);
                return Porta.process(text, key1);              // reciprocal
            case "bacon":
                if (mode.equals("attack")) return Baconian.attack(text);
                return mode.equals("encrypt") ? Baconian.encrypt(text, variant) : Baconian.decrypt(text, variant);
            case "foursquare":
                if (mode.equals("attack")) return FourSquare.attack(text);
                return mode.equals("encrypt") ? FourSquare.encrypt(text, key1, key2) : FourSquare.decrypt(text, key1, key2);
            case "trifid":
                if (mode.equals("attack")) return Trifid.attack(text);
                return mode.equals("encrypt") ? Trifid.encrypt(text, key1, period) : Trifid.decrypt(text, key1, period);
            default:
                throw new IllegalArgumentException("Unknown cipher");
        }
    }

    private static Map<String, String> parse(String body) {
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            int eq = pair.indexOf('=');
            if (eq < 0) continue;
            map.put(URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8),
                    URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
        }
        return map;
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private static void send(HttpExchange ex, int code, String type, String text) throws IOException {
        byte[] b = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }
}
