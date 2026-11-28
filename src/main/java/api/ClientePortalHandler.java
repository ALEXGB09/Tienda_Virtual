package api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import controller.ClienteAuthController;
import controller.ClientePortalController;
import exception.ValidationException;
import model.DetallePedido;
import model.Pedido;
import model.Producto;

public class ClientePortalHandler extends BaseHandler {

    private final ClientePortalController portalController;
    private final ClienteAuthController authController;

    public ClientePortalHandler(ClientePortalController portalController, ClienteAuthController authController) {
        this.portalController = portalController;
        this.authController = authController;
    }

    @Override
    protected void doHandle(HttpExchange exchange, String method) throws Exception {
        String path = exchange.getRequestURI().getPath();
        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }

        // 1. Catálogo para clientes: /api/cliente/productos o /api/cliente/catalogo
        if (path.equals("/api/cliente/productos") || path.equals("/api/cliente/catalogo")) {
            if ("GET".equalsIgnoreCase(method)) {
                Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getRawQuery());
                String idParam = queryParams.get("id");
                if (idParam != null && !idParam.trim().isEmpty()) {
                    Producto prod = portalController.consultarProducto(idParam);
                    sendJson(exchange, 200, prod);
                } else {
                    List<Producto> productos = portalController.listarCatalogoActivo();
                    sendJson(exchange, 200, productos);
                }
            } else {
                exchange.getResponseHeaders().set("Allow", "GET, OPTIONS");
                sendError(exchange, 405, "Método HTTP " + method + " no permitido en " + path + ". Use GET.");
            }
            return;
        }

        // 2. Pedidos del cliente autenticado: /api/cliente/pedidos
        if (path.equals("/api/cliente/pedidos")) {
            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");

            switch (method) {
                case "GET": {
                    Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getRawQuery());
                    String idParam = queryParams.get("id");
                    if (idParam != null && !idParam.trim().isEmpty()) {
                        Pedido pedido = portalController.consultarMiPedido(authHeader, idParam);
                        sendJson(exchange, 200, pedido);
                    } else {
                        List<Pedido> misPedidos = portalController.listarMisPedidos(authHeader);
                        sendJson(exchange, 200, misPedidos);
                    }
                    break;
                }

                case "POST": {
                    String body = readBody(exchange);
                    JsonNode json = JsonUtils.parseTree(body);

                    String direccionEnvio = json.hasNonNull("direccion_envio")
                            ? json.get("direccion_envio").asText().trim()
                            : "Dirección Principal";

                    List<DetallePedido> detalles = new ArrayList<>();

                    if (json.has("detalles") && json.get("detalles").isArray()) {
                        JsonNode arrayNode = json.get("detalles");
                        if (arrayNode.isEmpty()) {
                            throw new ValidationException("La lista de 'detalles' no puede estar vacía.");
                        }
                        for (JsonNode itemNode : arrayNode) {
                            if (!itemNode.hasNonNull("producto_id") || itemNode.get("producto_id").asText().trim().isEmpty()) {
                                throw new ValidationException("Cada producto en 'detalles' debe especificar 'producto_id'.");
                            }
                            String productoId = itemNode.get("producto_id").asText().trim();
                            int cantidad = itemNode.hasNonNull("cantidad") ? itemNode.get("cantidad").asInt() : 1;
                            if (cantidad <= 0) {
                                throw new ValidationException("La cantidad para el producto " + productoId + " debe ser mayor a 0.");
                            }
                            detalles.add(new DetallePedido(null, null, productoId, cantidad, 0.0));
                        }
                    } else if (json.hasNonNull("producto_id")) {
                        String productoId = json.get("producto_id").asText().trim();
                        if (productoId.isEmpty()) {
                            throw new ValidationException("El campo 'producto_id' no puede estar vacío.");
                        }
                        int cantidad = json.hasNonNull("cantidad") ? json.get("cantidad").asInt() : 1;
                        if (cantidad <= 0) {
                            throw new ValidationException("La cantidad debe ser mayor a 0.");
                        }
                        detalles.add(new DetallePedido(null, null, productoId, cantidad, 0.0));
                    } else {
                        throw new ValidationException("Debe especificar 'detalles' o 'producto_id' para realizar su pedido.");
                    }

                    Pedido pedidoRealizado = portalController.realizarPedido(authHeader, direccionEnvio, detalles);
                    sendJson(exchange, 201, pedidoRealizado);
                    break;
                }

                default:
                    exchange.getResponseHeaders().set("Allow", "GET, POST, OPTIONS");
                    sendError(exchange, 405, "Método HTTP " + method + " no permitido en /api/cliente/pedidos.");
            }
            return;
        }

        sendError(exchange, 404, "Ruta no encontrada en el portal de clientes: " + path);
    }
}
