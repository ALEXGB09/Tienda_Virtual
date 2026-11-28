package api;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import data_access.dao.ClienteDAO;
import data_access.dao.PedidoDAO;
import data_access.dao.ProductoDAO;
import data_access.dao.StockDAO;
import data_access.impl.MemoryDAOFactory;

public class ClienteAuthApiIntegrationTest {

    private static RestServer server;
    private static final int TEST_PORT = 8094;
    private static final String BASE_URL = "http://localhost:" + TEST_PORT;
    private static HttpClient client;

    @BeforeAll
    public static void startServer() throws Exception {
        MemoryDAOFactory.reiniciarDatos();
        ProductoDAO pDAO = MemoryDAOFactory.getProductoDAO();
        StockDAO sDAO = MemoryDAOFactory.getStockDAO();
        ClienteDAO cDAO = MemoryDAOFactory.getClienteDAO();
        PedidoDAO oDAO = MemoryDAOFactory.getPedidoDAO();

        server = new RestServer(TEST_PORT, pDAO, sDAO, cDAO, oDAO);
        server.start();
        client = HttpClient.newHttpClient();
    }

    @AfterAll
    public static void stopServer() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    public void testFlujoCompletoClienteRegistroLoginCatalogoPedido() throws Exception {
        // 1. Registro de cliente
        String registroJson = """
            {
                "nombre": "Mariana",
                "apellido": "Guzman",
                "email": "mariana.guzman@test.com",
                "password": "PasswordSegura123*",
                "telefono": "+573123456789",
                "direccion": "Calle 72 # 11-86, Bogota"
            }
            """;

        HttpRequest reqRegistro = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(registroJson))
                .build();

        HttpResponse<String> resRegistro = client.send(reqRegistro, HttpResponse.BodyHandlers.ofString());
        assertEquals(201, resRegistro.statusCode());
        JsonNode jsonRegistro = JsonUtils.parseTree(resRegistro.body());
        assertTrue(jsonRegistro.hasNonNull("token"));
        String tokenRegistro = jsonRegistro.get("token").asText();

        // 2. Login con las credenciales registradas
        String loginJson = """
            {
                "email": "mariana.guzman@test.com",
                "password": "PasswordSegura123*"
            }
            """;

        HttpRequest reqLogin = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginJson))
                .build();

        HttpResponse<String> resLogin = client.send(reqLogin, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resLogin.statusCode());
        JsonNode jsonLogin = JsonUtils.parseTree(resLogin.body());
        assertTrue(jsonLogin.hasNonNull("token"));
        String authToken = jsonLogin.get("token").asText();

        // 3. Consultar perfil autenticado (/api/auth/me)
        HttpRequest reqMe = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/me"))
                .header("Authorization", "Bearer " + authToken)
                .GET()
                .build();

        HttpResponse<String> resMe = client.send(reqMe, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resMe.statusCode());
        JsonNode jsonMe = JsonUtils.parseTree(resMe.body());
        assertEquals("Mariana", jsonMe.get("nombre").asText());
        assertEquals("mariana.guzman@test.com", jsonMe.get("email").asText());
        assertEquals("CLIENTE", jsonMe.get("rol").asText());

        // 4. Consultar catálogo de productos como cliente
        HttpRequest reqCat = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cliente/productos"))
                .GET()
                .build();

        HttpResponse<String> resCat = client.send(reqCat, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resCat.statusCode());
        assertTrue(resCat.body().contains("Laptop Gaming Pro 15"));

        // 5. Intentar realizar pedido sin token (debe retornar 401 Unauthorized)
        String pedidoJson = """
            {
                "direccion_envio": "Av. Chile # 7-45, Bogota",
                "producto_id": "PROD002",
                "cantidad": 2
            }
            """;

        HttpRequest reqPedidoSinToken = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cliente/pedidos"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(pedidoJson))
                .build();

        HttpResponse<String> resPedidoSinToken = client.send(reqPedidoSinToken, HttpResponse.BodyHandlers.ofString());
        assertEquals(401, resPedidoSinToken.statusCode());

        // 6. Realizar pedido como cliente autenticado (debe retornar 201 Created)
        HttpRequest reqPedidoConToken = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cliente/pedidos"))
                .header("Authorization", "Bearer " + authToken)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(pedidoJson))
                .build();

        HttpResponse<String> resPedidoConToken = client.send(reqPedidoConToken, HttpResponse.BodyHandlers.ofString());
        assertEquals(201, resPedidoConToken.statusCode());
        JsonNode jsonPedido = JsonUtils.parseTree(resPedidoConToken.body());
        assertTrue(jsonPedido.hasNonNull("pedido_id"));
        assertEquals("COMPLETADO", jsonPedido.get("estado").asText());

        // 7. Consultar mis pedidos como cliente autenticado
        HttpRequest reqMisPedidos = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/cliente/pedidos"))
                .header("Authorization", "Bearer " + authToken)
                .GET()
                .build();

        HttpResponse<String> resMisPedidos = client.send(reqMisPedidos, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resMisPedidos.statusCode());
        JsonNode jsonMisPedidos = JsonUtils.parseTree(resMisPedidos.body());
        assertTrue(jsonMisPedidos.isArray());
        assertTrue(jsonMisPedidos.size() >= 1);

        // 8. Logout
        HttpRequest reqLogout = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/logout"))
                .header("Authorization", "Bearer " + authToken)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> resLogout = client.send(reqLogout, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resLogout.statusCode());

        // 9. Verificar que el token quedó invalidado tras el logout
        HttpResponse<String> resMePostLogout = client.send(reqMe, HttpResponse.BodyHandlers.ofString());
        assertEquals(401, resMePostLogout.statusCode());
    }
}
