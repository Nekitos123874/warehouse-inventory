import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class App {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("SERVER_PORT", "8082"));
        String productUrl = System.getenv().getOrDefault("PRODUCT_SERVICE_URL", "http://product-service:8081");
        String auditUrl = System.getenv().getOrDefault("AUDIT_SERVICE_URL", "http://audit-service:8083");
        
        HttpClient client = HttpClient.newHttpClient();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        server.createContext("/inventory", exchange -> {
            System.out.println("[inventory-service] Received request. Calling product-service...");
            
            try {
                // 1. Проверяем товар в product-service
                HttpRequest req = HttpRequest.newBuilder().uri(URI.create(productUrl + "/products")).GET().build();
                client.send(req, HttpResponse.BodyHandlers.ofString());
                
                // 2. Отправляем событие в audit-service
                HttpRequest auditReq = HttpRequest.newBuilder().uri(URI.create(auditUrl + "/audit")).POST(HttpRequest.BodyPublishers.ofString("{}")).build();
                client.send(auditReq, HttpResponse.BodyHandlers.ofString());
                
                String response = "{\"balance\": 70, \"status\": \"operation_success\"}";
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                exchange.sendResponseHeaders(500, -1);
            }
        });
        
        server.start();
        System.out.println("[inventory-service] Started on port " + port);
    }
}