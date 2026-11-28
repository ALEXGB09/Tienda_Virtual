package data_access.dao;

import java.util.List;
import model.Cliente;

public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws Exception;
    Cliente obtenerPorId(String id) throws Exception;
    boolean insertar(Cliente cliente) throws Exception;

    default Cliente obtenerPorEmail(String email) throws Exception {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        for (Cliente c : obtenerTodos()) {
            if (c.getEmail() != null && c.getEmail().trim().equalsIgnoreCase(email.trim())) {
                return c;
            }
        }
        return null;
    }
}
