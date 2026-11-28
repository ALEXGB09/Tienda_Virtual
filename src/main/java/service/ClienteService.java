package service;

import java.time.LocalDate;
import java.util.List;

import data_access.dao.ClienteDAO;
import exception.ConflictException;
import exception.ResourceNotFoundException;
import exception.ValidationException;
import model.Cliente;

public class ClienteService {

    private final ClienteDAO clienteDAO;

    public ClienteService(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public ClienteDAO getClienteDAO() {
        return clienteDAO;
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.obtenerTodos();
    }

    public Cliente buscarCliente(String clienteId) {
        if (estaVacio(clienteId)) {
            throw new ValidationException("El ID del cliente no puede estar vacío.");
        }

        Cliente cliente = clienteDAO.obtenerPorId(clienteId.trim());

        if (cliente == null) {
            throw new ResourceNotFoundException(
                    "No se encontró ningún cliente con el ID: " + clienteId.trim()
            );
        }

        return cliente;
    }

    public boolean registrarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new ValidationException("Los datos del cliente no pueden ser nulos.");
        }

        if (estaVacio(cliente.getCliente_id())) {
            throw new ValidationException("El ID del cliente es obligatorio.");
        }

        if (estaVacio(cliente.getNombre())) {
            throw new ValidationException("El nombre del cliente es obligatorio.");
        }

        if (estaVacio(cliente.getApellido())) {
            throw new ValidationException("El apellido del cliente es obligatorio.");
        }

        if (estaVacio(cliente.getEmail()) || !cliente.getEmail().contains("@")) {
            throw new ValidationException("Se requiere una dirección de correo electrónico válida.");
        }

        String idCliente = cliente.getCliente_id().trim();
        String email = cliente.getEmail().trim();

        if (clienteDAO.obtenerPorId(idCliente) != null) {
            throw new ConflictException("Ya existe un cliente con el ID: " + idCliente);
        }

        if (clienteDAO.obtenerPorEmail(email) != null) {
            throw new ConflictException("Ya existe un cliente registrado con el correo: " + email);
        }

        if (estaVacio(cliente.getFecha_registro())) {
            cliente.setFecha_registro(LocalDate.now().toString());
        }

        cliente.setCliente_id(idCliente);
        cliente.setNombre(cliente.getNombre().trim());
        cliente.setApellido(cliente.getApellido().trim());
        cliente.setEmail(email);

        return clienteDAO.insertar(cliente);
    }
}