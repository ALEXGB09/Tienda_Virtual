package data_access.dao;

import java.util.ArrayList;
import java.util.List;
import model.Pedido;

public interface PedidoDAO {
    List<Pedido> obtenerTodos() throws Exception;
    Pedido obtenerPorId(String id) throws Exception;
    boolean insertarPedidoConDetalles(Pedido pedido) throws Exception;

    default List<Pedido> obtenerPorClienteId(String clienteId) throws Exception {
        List<Pedido> list = new ArrayList<>();
        if (clienteId == null || clienteId.trim().isEmpty()) {
            return list;
        }
        for (Pedido p : obtenerTodos()) {
            if (p.getCliente_id() != null && p.getCliente_id().trim().equalsIgnoreCase(clienteId.trim())) {
                list.add(p);
            }
        }
        return list;
    }
}
