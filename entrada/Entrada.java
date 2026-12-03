import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class Entrada {

    // Nombre del servicio, no localhost
    private static final String PROCESADOR_URL =
            System.getenv().getOrDefault("PROCESADOR_URL", "http://procesador:8080");

    private static final HttpClient CLIENTE = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static void main(String[] args) throws Exception {
        int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", puerto), 0);

        server.createContext("/subtotal", exchange -> {
            String query = exchange.getRequestURI().getRawQuery();
            String destino = PROCESADOR_URL + "/calcular" + (query == null ? "" : "?" + query);
            System.out.println("entrada: reenviando a " + destino);
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(destino))
                        .timeout(Duration.ofSeconds(5))
                        .GET()
                        .build();
                HttpResponse<String> resp = CLIENTE.send(req, HttpResponse.BodyHandlers.ofString());
                responder(exchange, resp.statusCode(), resp.body());
            } catch (Exception e) {
                System.out.println("entrada: error al contactar procesador: " + e);
                responder(exchange, 502,
                        "{\"error\":\"No se pudo contactar a procesador en " + PROCESADOR_URL + "\"}");
            }
        });

        server.start();
        System.out.println("entrada escuchando en " + puerto + ", procesador en " + PROCESADOR_URL);
    }

    static void responder(HttpExchange ex, int codigo, String cuerpo) throws IOException {
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
