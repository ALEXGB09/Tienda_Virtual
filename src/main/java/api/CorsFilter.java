
package api;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Set;

public class CorsFilter extends Filter {

    private static final Set<String> ORIGENES_PERMITIDOS = Set.of(
        "http://127.0.0.1:5500",
        "http://localhost:5500"
    );

    @Override
    public String description() {
        return "Permite solicitudes CORS desde el frontend local";
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain)
            throws IOException {

        String origen = exchange.getRequestHeaders()
                .getFirst("Origin");

        if (origen != null && ORIGENES_PERMITIDOS.contains(origen)) {
            exchange.getResponseHeaders()
                    .set("Access-Control-Allow-Origin", origen);

            exchange.getResponseHeaders()
                    .set("Vary", "Origin");
        }

        exchange.getResponseHeaders()
                .set("Access-Control-Allow-Methods",
                     "GET, POST, PUT, DELETE, OPTIONS");

        exchange.getResponseHeaders()
                .set("Access-Control-Allow-Headers",
                     "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(
                exchange.getRequestMethod())) {

            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        chain.doFilter(exchange);
    }
}
