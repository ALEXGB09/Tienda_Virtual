package service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import data_access.dao.ClienteDAO;
import data_access.dao.PedidoDAO;
import data_access.dao.ProductoDAO;
import data_access.dao.StockDAO;
import data_access.impl.MemoryDAOFactory;
import exception.ResourceNotFoundException;
import model.DetallePedido;
import model.Pedido;
import model.Producto;
import model.dto.AuthResponseDTO;
import model.dto.RegistroClienteDTO;

public class ClientePortalServiceTest {

    private ClientePortalService portalService;
    private ClienteAuthService authService;
    private ProductoService productoService;
    private VentaService ventaService;
    private PedidoService pedidoService;
    private StockDAO stockDAO;

    private String tokenCliente;

    @BeforeEach
    public void setUp() throws Exception {
        MemoryDAOFactory.reiniciarDatos();
        ClienteDAO clienteDAO = MemoryDAOFactory.getClienteDAO();
        ProductoDAO productoDAO = MemoryDAOFactory.getProductoDAO();
        stockDAO = MemoryDAOFactory.getStockDAO();
        PedidoDAO pedidoDAO = MemoryDAOFactory.getPedidoDAO();

        authService = new ClienteAuthService(clienteDAO);
        productoService = new ProductoService(productoDAO, stockDAO);
        pedidoService = new PedidoService(pedidoDAO);
        ventaService = new VentaService(pedidoDAO, stockDAO, productoDAO, clienteDAO);

        portalService = new ClientePortalService(authService, productoService, ventaService, pedidoService);

        // Registrar cliente de prueba
        RegistroClienteDTO reg = new RegistroClienteDTO(
                "CLI_PORTAL_01",
                "Andres",
                "Navarro",
                "andres.navarro@test.com",
                "Password123*",
                "+573001239876",
                "Calle 50 # 10-20"
        );
        AuthResponseDTO authRes = authService.registrar(reg);
        tokenCliente = "Bearer " + authRes.getToken();
    }

    @Test
    public void testListarCatalogoActivo() throws Exception {
        List<Producto> catalogo = portalService.listarCatalogoActivo();
        assertNotNull(catalogo);
        assertFalse(catalogo.isEmpty());
        assertTrue(catalogo.stream().allMatch(Producto::isEstado_activo));
    }

    @Test
    public void testRealizarPedidoComoClienteYDescontarStock() throws Exception {
        int stockInicial = stockDAO.obtenerPorProductoId("PROD002").getCantidad_disponible();

        List<DetallePedido> items = new ArrayList<>();
        items.add(new DetallePedido(null, null, "PROD002", 3, 0.0));

        Pedido pedido = portalService.realizarPedidoComoCliente(
                tokenCliente,
                "Carrera 15 # 80-20, Bogota",
                items
        );

        assertNotNull(pedido);
        assertEquals("CLI_PORTAL_01", pedido.getCliente_id());
        assertEquals("COMPLETADO", pedido.getEstado());
        assertEquals(360000.0, pedido.getMonto_total());

        int stockFinal = stockDAO.obtenerPorProductoId("PROD002").getCantidad_disponible();
        assertEquals(stockInicial - 3, stockFinal);
    }

    @Test
    public void testListarMisPedidos() throws Exception {
        List<DetallePedido> items = new ArrayList<>();
        items.add(new DetallePedido(null, null, "PROD001", 1, 0.0));
        portalService.realizarPedidoComoCliente(tokenCliente, "Dir 1", items);

        List<Pedido> misPedidos = portalService.listarMisPedidos(tokenCliente);
        assertNotNull(misPedidos);
        assertEquals(1, misPedidos.size());
        assertEquals("CLI_PORTAL_01", misPedidos.get(0).getCliente_id());
    }

    @Test
    public void testConsultarMiPedidoPorId() throws Exception {
        List<DetallePedido> items = new ArrayList<>();
        items.add(new DetallePedido(null, null, "PROD003", 2, 0.0));
        Pedido creado = portalService.realizarPedidoComoCliente(tokenCliente, "Dir 2", items);

        Pedido consultado = portalService.consultarMiPedidoPorId(tokenCliente, creado.getPedido_id());
        assertNotNull(consultado);
        assertEquals(creado.getPedido_id(), consultado.getPedido_id());
        assertEquals("CLI_PORTAL_01", consultado.getCliente_id());
    }

    @Test
    public void testConsultarPedidoDeOtroClienteFalla() throws Exception {
        // Registrar un segundo cliente
        AuthResponseDTO auth2 = authService.registrar(new RegistroClienteDTO(
                "CLI_PORTAL_02", "Elena", "Rios", "elena@test.com", "Password123*", null, null
        ));
        String tokenElena = "Bearer " + auth2.getToken();

        // El primer cliente hace un pedido
        List<DetallePedido> items = new ArrayList<>();
        items.add(new DetallePedido(null, null, "PROD002", 1, 0.0));
        Pedido pedidoAndres = portalService.realizarPedidoComoCliente(tokenCliente, "Dir Andres", items);

        // Elena intenta consultar el pedido de Andres
        assertThrows(ResourceNotFoundException.class, () -> {
            portalService.consultarMiPedidoPorId(tokenElena, pedidoAndres.getPedido_id());
        });
    }
}
