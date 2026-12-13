import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class App {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("SERVER_PORT", "8080"));
        String inventoryUrl = System.getenv().getOrDefault("INVENTORY_SERVICE_URL", "http://inventory-service:8082");
        
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        HttpClient client = HttpClient.newHttpClient();
        
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            System.out.println("[gateway] Received request: " + path);
            
            if (path.startsWith("/api/inventory")) {
                try {
                    // Пересылаем запрос в Inventory Service
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create(inventoryUrl + "/inventory"))
                            .GET().build();
                    HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
                    
                    byte[] responseBytes = res.body().getBytes("UTF-8");
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, responseBytes.length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(responseBytes);
                    os.close();
                } catch (Exception e) {
                    System.out.println("[gateway] Error: " + e.getMessage());
                    exchange.sendResponseHeaders(500, -1);
                }
            } else {
                String response = "{\"message\": \"Routed through Gateway successfully!\"}";
                byte[] responseBytes = response.getBytes("UTF-8");
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, responseBytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(responseBytes);
                os.close();
            }
        });
        
        server.start();
        System.out.println("[gateway] Started on port " + port);
    }
}