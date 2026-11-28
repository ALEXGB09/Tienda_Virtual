package data_access.dao;

import java.util.List;
import model.Cliente;

public interface ClienteDAO {

    List<Cliente> obtenerTodos();

    Cliente obtenerPorId(String id);

    boolean insertar(Cliente cliente);

    default Cliente obtenerPorEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        for (Cliente cliente : obtenerTodos()) {
            if (cliente.getEmail() != null
                    && cliente.getEmail().trim().equalsIgnoreCase(email.trim())) {
                return cliente;
            }
        }

        return null;
    }
}