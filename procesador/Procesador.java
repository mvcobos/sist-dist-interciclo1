import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Procesador {

    public static void main(String[] args) throws Exception {
        int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", puerto), 0);

        server.createContext("/calcular", exchange -> {
            try {
                Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
                if (!params.containsKey("cantidad") || !params.containsKey("precio")) {
                    responder(exchange, 400, "{\"error\":\"Faltan parametros: cantidad y precio\"}");
                    return;
                }
                double cantidad = Double.parseDouble(params.get("cantidad"));
                double precio = Double.parseDouble(params.get("precio"));
                double subtotal = cantidad * precio;

                System.out.printf("procesador: %s x %s = %s%n", fmt(cantidad), fmt(precio), fmt(subtotal));
                String json = String.format(
                        "{\"cantidad\":%s,\"precio\":%s,\"subtotal\":%s}",
                        fmt(cantidad), fmt(precio), fmt(subtotal));
                responder(exchange, 200, json);
            } catch (NumberFormatException e) {
                responder(exchange, 400, "{\"error\":\"cantidad y precio deben ser numericos\"}");
            }
        });

        server.start();
        System.out.println("procesador escuchando en " + puerto);
    }

    static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) return params;
        for (String par : query.split("&")) {
            String[] kv = par.split("=", 2);
            if (kv.length == 2) {
                params.put(java.net.URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                           java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return params;
    }

    // 12 en vez de 12.0
    static String fmt(double d) {
        return (d == Math.rint(d) && !Double.isInfinite(d)) ? String.valueOf((long) d) : String.valueOf(d);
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
