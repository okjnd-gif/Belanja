import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

public class WebServer {
    private static final int PORT = 8080;
    private static final String HOSTNAME = "ndowee.phone";
    private static final String WEB_ROOT = "."; // Current directory

    public static void main(String[] args) throws IOException {
        // Create HTTP server
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Create context for root path
        server.createContext("/", new StaticFileHandler());

        // Set executor
        server.setExecutor(Executors.newCachedThreadPool());

        // Start server
        server.start();

        System.out.println("🚀 Web Server Started!");
        System.out.println("📍 Access your POS system at:");
        System.out.println("   http://localhost:" + PORT + "/iPhone_POS.html");
        System.out.println("   or");
        System.out.println("   http://" + HOSTNAME + ":" + PORT + "/iPhone_POS.html");
        System.out.println("\n💡 To use custom hostname '" + HOSTNAME + "', add this line to your hosts file:");
        System.out.println("   127.0.0.1    " + HOSTNAME);
        System.out.println("\n🔄 Server is running... Press Ctrl+C to stop");
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();

            // Default to index.html if root is requested
            if (requestPath.equals("/")) {
                requestPath = "/iPhone_POS.html";
            }

            // Remove leading slash
            String filePath = requestPath.substring(1);

            // Security check - prevent directory traversal
            if (filePath.contains("..") || filePath.startsWith("/")) {
                sendError(exchange, 403, "Forbidden");
                return;
            }

            Path path = Paths.get(WEB_ROOT, filePath);

            if (Files.exists(path) && !Files.isDirectory(path)) {
                // Determine content type
                String contentType = getContentType(filePath);

                // Read file
                byte[] fileBytes = Files.readAllBytes(path);

                // Send response
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, fileBytes.length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(fileBytes);
                }
            } else {
                sendError(exchange, 404, "File not found: " + filePath);
            }
        }

        private void sendError(HttpExchange exchange, int code, String message) throws IOException {
            String response = "<html><body><h1>Error " + code + "</h1><p>" + message + "</p></body></html>";
            exchange.sendResponseHeaders(code, response.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        }

        private String getContentType(String fileName) {
            if (fileName.endsWith(".html") || fileName.endsWith(".htm")) {
                return "text/html; charset=UTF-8";
            } else if (fileName.endsWith(".css")) {
                return "text/css";
            } else if (fileName.endsWith(".js")) {
                return "application/javascript";
            } else if (fileName.endsWith(".png")) {
                return "image/png";
            } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                return "image/jpeg";
            } else if (fileName.endsWith(".gif")) {
                return "image/gif";
            } else if (fileName.endsWith(".ico")) {
                return "image/x-icon";
            } else {
                return "text/plain";
            }
        }
    }
}