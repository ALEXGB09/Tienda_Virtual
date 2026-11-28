package service;

import java.util.List;

import data_access.dao.PedidoDAO;
import exception.ResourceNotFoundException;
import exception.ValidationException;
import model.Pedido;

public class PedidoService {

    private final PedidoDAO pedidoDAO;

    public PedidoService(PedidoDAO pedidoDAO) {
        this.pedidoDAO = pedidoDAO;
    }

    public List<Pedido> listarPedidos() throws Exception {
        return pedidoDAO.obtenerTodos();
    }

    public Pedido buscarPorId(String id) throws Exception {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("El ID del pedido no puede estar vacío.");
        }

        Pedido pedido = pedidoDAO.obtenerPorId(id.trim());
        if (pedido == null) {
            throw new ResourceNotFoundException("No se encontró ningún pedido con el ID: " + id.trim());
        }
        return pedido;
    }

    public List<Pedido> listarPedidosPorCliente(String clienteId) throws Exception {
        if (clienteId == null || clienteId.trim().isEmpty()) {
            throw new ValidationException("El ID del cliente no puede estar vacío.");
        }
        return pedidoDAO.obtenerPorClienteId(clienteId.trim());
    }

    public Pedido buscarPedidoDeCliente(String clienteId, String pedidoId) throws Exception {
        if (clienteId == null || clienteId.trim().isEmpty()) {
            throw new ValidationException("El ID del cliente no puede estar vacío.");
        }
        Pedido pedido = buscarPorId(pedidoId);
        if (!pedido.getCliente_id().equalsIgnoreCase(clienteId.trim())) {
            throw new ResourceNotFoundException("No se encontró ningún pedido con el ID " + pedidoId + " para este cliente.");
        }
        return pedido;
    }
}
