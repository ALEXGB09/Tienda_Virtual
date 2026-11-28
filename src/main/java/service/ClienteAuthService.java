package service;

import java.time.LocalDate;
import data_access.dao.ClienteDAO;
import exception.ConflictException;
import exception.UnauthorizedException;
import exception.ValidationException;
import model.Cliente;
import model.dto.AuthResponseDTO;
import model.dto.LoginDTO;
import model.dto.RegistroClienteDTO;
import security.PasswordUtil;
import security.TokenService;

public class ClienteAuthService {

    private final ClienteDAO clienteDAO;
    private final TokenService tokenService;

    public ClienteAuthService(ClienteDAO clienteDAO, TokenService tokenService) {
        this.clienteDAO = clienteDAO;
        this.tokenService = tokenService;
    }

    public ClienteAuthService(ClienteDAO clienteDAO) {
        this(clienteDAO, new TokenService());
    }

    public TokenService getTokenService() {
        return tokenService;
    }

    public AuthResponseDTO registrar(RegistroClienteDTO dto) throws Exception {
        if (dto == null) {
            throw new ValidationException("Los datos de registro no pueden estar vacíos.");
        }

        if (dto.getNombre() == null || dto.getNombre().trim().isEmpty()) {
            throw new ValidationException("El nombre es obligatorio.");
        }

        if (dto.getApellido() == null || dto.getApellido().trim().isEmpty()) {
            throw new ValidationException("El apellido es obligatorio.");
        }

        if (dto.getEmail() == null || !dto.getEmail().contains("@")) {
            throw new ValidationException("Se requiere un correo electrónico válido.");
        }

        if (dto.getPassword() == null || dto.getPassword().trim().length() < 6) {
            throw new ValidationException("La contraseña es obligatoria y debe tener al menos 6 caracteres.");
        }

        String emailLimpio = dto.getEmail().trim().toLowerCase();

        // Validar si el correo ya existe
        Cliente existentePorEmail = clienteDAO.obtenerPorEmail(emailLimpio);
        if (existentePorEmail != null) {
            throw new ConflictException("Ya existe un cliente registrado con el correo: " + emailLimpio);
        }

        // Generar o validar cliente_id
        String clienteId = dto.getCliente_id();
        if (clienteId == null || clienteId.trim().isEmpty()) {
            clienteId = "CLI_" + System.currentTimeMillis();
        } else {
            clienteId = clienteId.trim();
            if (clienteDAO.obtenerPorId(clienteId) != null) {
                throw new ConflictException("Ya existe un cliente con el ID: " + clienteId);
            }
        }

        String passwordHash = PasswordUtil.hashPassword(dto.getPassword());
        String fechaRegistro = LocalDate.now().toString();
        String telefono = (dto.getTelefono() != null) ? dto.getTelefono().trim() : "";

        Cliente nuevoCliente = new Cliente(
                clienteId,
                dto.getNombre().trim(),
                dto.getApellido().trim(),
                emailLimpio,
                telefono,
                fechaRegistro,
                passwordHash,
                "CLIENTE"
        );

        boolean guardado = clienteDAO.insertar(nuevoCliente);
        if (!guardado) {
            throw new RuntimeException("No fue posible registrar al cliente en el sistema.");
        }

        TokenService.SesionCliente sesion = tokenService.crearSesion(nuevoCliente);
        return new AuthResponseDTO(sesion.getToken(), nuevoCliente);
    }

    public AuthResponseDTO login(LoginDTO dto) throws Exception {
        if (dto == null) {
            throw new ValidationException("Debe ingresar las credenciales de acceso.");
        }

        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            throw new ValidationException("El correo electrónico es obligatorio.");
        }

        if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            throw new ValidationException("La contraseña es obligatoria.");
        }

        String emailLimpio = dto.getEmail().trim().toLowerCase();
        Cliente cliente = clienteDAO.obtenerPorEmail(emailLimpio);

        if (cliente == null) {
            throw new UnauthorizedException("Credenciales inválidas: correo o contraseña incorrectos.");
        }

        if (cliente.getPassword_hash() == null || cliente.getPassword_hash().trim().isEmpty()) {
            throw new UnauthorizedException("El usuario no tiene una contraseña configurada en el sistema.");
        }

        boolean passValido = PasswordUtil.verificarPassword(dto.getPassword(), cliente.getPassword_hash());
        if (!passValido) {
            throw new UnauthorizedException("Credenciales inválidas: correo o contraseña incorrectos.");
        }

        TokenService.SesionCliente sesion = tokenService.crearSesion(cliente);
        return new AuthResponseDTO(sesion.getToken(), cliente);
    }

    public Cliente obtenerClienteAutenticado(String authHeader) throws Exception {
        TokenService.SesionCliente sesion = tokenService.validarToken(authHeader);
        Cliente cliente = clienteDAO.obtenerPorId(sesion.getClienteId());
        if (cliente == null) {
            throw new UnauthorizedException("El cliente autenticado ya no existe en el sistema.");
        }
        return cliente;
    }

    public void cerrarSesion(String authHeader) {
        tokenService.cerrarSesion(authHeader);
    }
}
