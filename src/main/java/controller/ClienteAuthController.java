package controller;

import exception.ValidationException;
import model.Cliente;
import model.dto.AuthResponseDTO;
import model.dto.ClientePerfilDTO;
import model.dto.LoginDTO;
import model.dto.RegistroClienteDTO;
import service.ClienteAuthService;

public class ClienteAuthController {

    private final ClienteAuthService authService;

    public ClienteAuthController(ClienteAuthService authService) {
        this.authService = authService;
    }

    public ClienteAuthService getAuthService() {
        return authService;
    }

    public AuthResponseDTO registrar(RegistroClienteDTO dto) throws Exception {
        return authService.registrar(dto);
    }

    public AuthResponseDTO login(LoginDTO dto) throws Exception {
        return authService.login(dto);
    }

    public ClientePerfilDTO obtenerPerfil(String authHeader) throws Exception {
        if (authHeader == null || authHeader.trim().isEmpty()) {
            throw new ValidationException("Cabecera Authorization obligatoria.");
        }
        Cliente c = authService.obtenerClienteAutenticado(authHeader);
        return new ClientePerfilDTO(
                c.getCliente_id(),
                c.getNombre(),
                c.getApellido(),
                c.getEmail(),
                c.getTelefono(),
                c.getFecha_registro(),
                c.getRol()
        );
    }

    public void cerrarSesion(String authHeader) {
        authService.cerrarSesion(authHeader);
    }
}
