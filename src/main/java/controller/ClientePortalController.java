package controller;

import java.util.List;
import model.DetallePedido;
import model.Pedido;
import model.Producto;
import service.ClientePortalService;

public class ClientePortalController {

    private final ClientePortalService portalService;

    public ClientePortalController(ClientePortalService portalService) {
        this.portalService = portalService;
    }

    public ClientePortalService getPortalService() {
        return portalService;
    }

    public List<Producto> listarCatalogoActivo() throws Exception {
        return portalService.listarCatalogoActivo();
    }

    public Producto consultarProducto(String productoId) throws Exception {
        return portalService.consultarDetalleProducto(productoId);
    }

    public Pedido realizarPedido(String authHeader, String direccionEnvio, List<DetallePedido> items) throws Exception {
        return portalService.realizarPedidoComoCliente(authHeader, direccionEnvio, items);
    }

    public List<Pedido> listarMisPedidos(String authHeader) throws Exception {
        return portalService.listarMisPedidos(authHeader);
    }

    public Pedido consultarMiPedido(String authHeader, String pedidoId) throws Exception {
        return portalService.consultarMiPedidoPorId(authHeader, pedidoId);
    }
}
