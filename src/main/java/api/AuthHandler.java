package api;

import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import controller.ClienteAuthController;
import exception.ValidationException;
import model.dto.AuthResponseDTO;
import model.dto.ClientePerfilDTO;
import model.dto.LoginDTO;
import model.dto.RegistroClienteDTO;

public class AuthHandler extends BaseHandler {

    private final ClienteAuthController authController;

    public AuthHandler(ClienteAuthController authController) {
        this.authController = authController;
    }

    @Override
    protected void doHandle(HttpExchange exchange, String method) throws Exception {
        String path = exchange.getRequestURI().getPath();

        // Normalizar ruta quitando barras finales
        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }

        if (path.equals("/api/auth/register") || path.equals("/api/auth/registro")) {
            if ("POST".equalsIgnoreCase(method)) {
                handleRegistro(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "POST, OPTIONS");
                sendError(exchange, 405, "Método " + method + " no permitido en " + path + ". Use POST.");
            }
            return;
        }

        if (path.equals("/api/auth/login")) {
            if ("POST".equalsIgnoreCase(method)) {
                handleLogin(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "POST, OPTIONS");
                sendError(exchange, 405, "Método " + method + " no permitido en /api/auth/login. Use POST.");
            }
            return;
        }

        if (path.equals("/api/auth/me") || path.equals("/api/auth/perfil")) {
            if ("GET".equalsIgnoreCase(method)) {
                handlePerfil(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "GET, OPTIONS");
                sendError(exchange, 405, "Método " + method + " no permitido en " + path + ". Use GET.");
            }
            return;
        }

        if (path.equals("/api/auth/logout")) {
            if ("POST".equalsIgnoreCase(method)) {
                handleLogout(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "POST, OPTIONS");
                sendError(exchange, 405, "Método " + method + " no permitido en /api/auth/logout. Use POST.");
            }
            return;
        }

        sendError(exchange, 404, "Ruta no encontrada en el módulo de autenticación: " + path);
    }

    private void handleRegistro(HttpExchange exchange) throws Exception {
        String body = readBody(exchange);
        JsonNode json = JsonUtils.parseTree(body);

        String id = json.hasNonNull("cliente_id") ? json.get("cliente_id").asText().trim() : null;
        String nombre = json.hasNonNull("nombre") ? json.get("nombre").asText().trim() : null;
        String apellido = json.hasNonNull("apellido") ? json.get("apellido").asText().trim() : null;
        String email = json.hasNonNull("email") ? json.get("email").asText().trim() : null;
        String password = json.hasNonNull("password") ? json.get("password").asText() : null;
        String telefono = json.hasNonNull("telefono") ? json.get("telefono").asText().trim() : "";
        String direccion = json.hasNonNull("direccion") ? json.get("direccion").asText().trim() : "";

        RegistroClienteDTO dto = new RegistroClienteDTO(id, nombre, apellido, email, password, telefono, direccion);
        AuthResponseDTO response = authController.registrar(dto);

        sendJson(exchange, 201, response);
    }

    private void handleLogin(HttpExchange exchange) throws Exception {
        String body = readBody(exchange);
        JsonNode json = JsonUtils.parseTree(body);

        String email = json.hasNonNull("email") ? json.get("email").asText().trim() : null;
        String password = json.hasNonNull("password") ? json.get("password").asText() : null;

        LoginDTO dto = new LoginDTO(email, password);
        AuthResponseDTO response = authController.login(dto);

        sendJson(exchange, 200, response);
    }

    private void handlePerfil(HttpExchange exchange) throws Exception {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        ClientePerfilDTO perfil = authController.obtenerPerfil(authHeader);
        sendJson(exchange, 200, perfil);
    }

    private void handleLogout(HttpExchange exchange) throws Exception {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        authController.cerrarSesion(authHeader);
        sendJson(exchange, 200, Map.of("mensaje", "Sesión cerrada exitosamente"));
    }
}
