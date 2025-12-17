import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

/**
 * Simple embedded HTTP server to serve static files and accept bookings.
 * Run with: javac SimpleBookingServer.java && java SimpleBookingServer
 * Then open http://localhost:8000 in your browser.
 */
public class SimpleBookingServer {
    static final int PORT = 8000;
    static final File ROOT = new File(System.getProperty("user.dir"));

    // in-memory bookings storage
    static final List<Map<String,String>> BOOKINGS = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/book", new BookHandler());
        server.createContext("/bookings", new BookingsHandler());

        server.setExecutor(null);
        System.out.println("Starting server at http://localhost:" + PORT);
        server.start();
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            URI uri = ex.getRequestURI();
            String path = uri.getPath();

            // serve index.html for root
            if (path.equals("/") || path.equals("")) path = "/index.html";

            // Only serve GET requests
            if (!method.equalsIgnoreCase("GET")) {
                sendResponse(ex, 405, "Method Not Allowed");
                return;
            }

            // normalize and prevent path traversal
            File file = new File(ROOT, URLDecoder.decode(path, "UTF-8")).getCanonicalFile();
            if (!file.getPath().startsWith(ROOT.getCanonicalPath())) {
                sendResponse(ex, 403, "Forbidden");
                return;
            }

            if (!file.exists() || file.isDirectory()) {
                sendResponse(ex, 404, "Not Found");
                return;
            }

            String contentType = guessContentType(file.getName());
            ex.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
            byte[] bytes = Files.readAllBytes(file.toPath());
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    static class BookHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                // CORS preflight (if needed)
                ex.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
                ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                ex.sendResponseHeaders(204, -1);
                return;
            }

            if (!ex.getRequestMethod().equalsIgnoreCase("POST")) {
                sendResponse(ex, 405, "Method Not Allowed");
                return;
            }

            // read body
            String body;
            try (InputStreamReader isr = new InputStreamReader(ex.getRequestBody(), "UTF-8")) {
                body = readAll(isr);
            }

            Map<String,String> form = parseForm(body);

            String movie = form.getOrDefault("movie", "Unknown");
            String tickets = form.getOrDefault("tickets", "0");
            String total = form.getOrDefault("total", "0");

            Map<String,String> rec = new HashMap<>();
            rec.put("movie", movie);
            rec.put("tickets", tickets);
            rec.put("total", total);
            rec.put("time", new Date().toString());

            BOOKINGS.add(rec);

            String resp = "Booking saved: " + tickets + " ticket(s) for " + movie + ". Total: ₹" + total;
            ex.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
            sendResponse(ex, 200, resp);
        }
    }

    static class BookingsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            StringBuilder sb = new StringBuilder();
            sb.append("<html><head><meta charset=\"utf-8\"><title>Bookings</title></head><body>");
            sb.append("<h2>Bookings (in-memory)</h2><ul>");
            synchronized (BOOKINGS) {
                for (Map<String,String> b : BOOKINGS) {
                    sb.append("<li>")
                      .append("<strong>")
                      .append(escapeHtml(b.getOrDefault("movie","-")))
                      .append("</strong> — ")
                      .append(escapeHtml(b.getOrDefault("tickets","0")))
                      .append(" ticket(s) — ₹")
                      .append(escapeHtml(b.getOrDefault("total","0")))
                      .append(" (")
                      .append(escapeHtml(b.getOrDefault("time","")))
                      .append(")</li>");
                }
            }
            sb.append("</ul></body></html>");
            ex.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            sendResponse(ex, 200, sb.toString());
        }
    }

    // helpers
    static void sendResponse(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes("UTF-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    static String readAll(Reader r) throws IOException {
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[2048];
        int n;
        while ((n = r.read(buf)) > 0) sb.append(buf, 0, n);
        return sb.toString();
    }

    static Map<String,String> parseForm(String body) throws UnsupportedEncodingException {
        Map<String,String> map = new HashMap<>();
        if (body == null || body.isEmpty()) return map;
        String[] pairs = body.split("&");
        for (String p : pairs) {
            int idx = p.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(p.substring(0, idx), "UTF-8");
                String v = URLDecoder.decode(p.substring(idx + 1), "UTF-8");
                map.put(k, v);
            }
        }
        return map;
    }

    static String guessContentType(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".html") || n.endsWith(".htm")) return "text/html";
        if (n.endsWith(".css")) return "text/css";
        if (n.endsWith(".js")) return "application/javascript";
        if (n.endsWith(".json")) return "application/json";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
}

