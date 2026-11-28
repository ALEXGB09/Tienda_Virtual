package service;

import java.util.List;
import exception.ConflictException;
import exception.ResourceNotFoundException;
import exception.ValidationException;
import model.Cliente;
import model.DetallePedido;
import model.Pedido;
import model.Producto;

public class ClientePortalService {

    private final ClienteAuthService authService;
    private final ProductoService productoService;
    private final VentaService ventaService;
    private final PedidoService pedidoService;

    public ClientePortalService(
            ClienteAuthService authService,
            ProductoService productoService,
            VentaService ventaService,
            PedidoService pedidoService) {
        this.authService = authService;
        this.productoService = productoService;
        this.ventaService = ventaService;
        this.pedidoService = pedidoService;
    }

    public List<Producto> listarCatalogoActivo() throws Exception {
        return productoService.listarProductosActivos();
    }

    public Producto consultarDetalleProducto(String productoId) throws Exception {
        if (productoId == null || productoId.trim().isEmpty()) {
            throw new ValidationException("El ID del producto no puede estar vacío.");
        }
        Producto p = productoService.buscarPorId(productoId.trim());
        if (!p.isEstado_activo()) {
            throw new ConflictException("El producto '" + p.getNombre() + "' no se encuentra disponible actualmente.");
        }
        return p;
    }

    public Pedido realizarPedidoComoCliente(
            String authHeader,
            String direccionEnvio,
            List<DetallePedido> items) throws Exception {

        Cliente clienteAutenticado = authService.obtenerClienteAutenticado(authHeader);

        String dir = (direccionEnvio != null && !direccionEnvio.trim().isEmpty())
                ? direccionEnvio.trim()
                : "Dirección registrada de " + clienteAutenticado.getNombre();

        return ventaService.procesarVenta(clienteAutenticado.getCliente_id(), dir, items);
    }

    public List<Pedido> listarMisPedidos(String authHeader) throws Exception {
        Cliente clienteAutenticado = authService.obtenerClienteAutenticado(authHeader);
        return pedidoService.listarPedidosPorCliente(clienteAutenticado.getCliente_id());
    }

    public Pedido consultarMiPedidoPorId(String authHeader, String pedidoId) throws Exception {
        Cliente clienteAutenticado = authService.obtenerClienteAutenticado(authHeader);
        return pedidoService.buscarPedidoDeCliente(clienteAutenticado.getCliente_id(), pedidoId);
    }
}
