package service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import data_access.dao.ClienteDAO;
import data_access.impl.MemoryDAOFactory;
import exception.ConflictException;
import exception.UnauthorizedException;
import exception.ValidationException;
import model.Cliente;
import model.dto.AuthResponseDTO;
import model.dto.LoginDTO;
import model.dto.RegistroClienteDTO;

public class ClienteAuthServiceTest {

    private ClienteAuthService authService;
    private ClienteDAO clienteDAO;

    @BeforeEach
    public void setUp() {
        MemoryDAOFactory.reiniciarDatos();
        clienteDAO = MemoryDAOFactory.getClienteDAO();
        authService = new ClienteAuthService(clienteDAO);
    }

    @Test
    public void testRegistroClienteExitoso() throws Exception {
        RegistroClienteDTO dto = new RegistroClienteDTO(
                null,
                "Camila",
                "Torres",
                "camila.torres@test.com",
                "ClaveSegura123*",
                "+573112223344",
                "Calle 10 # 20-30"
        );

        AuthResponseDTO response = authService.registrar(dto);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertEquals("Bearer", response.getToken_tipo());
        assertNotNull(response.getCliente());
        assertEquals("Camila", response.getCliente().getNombre());
        assertEquals("camila.torres@test.com", response.getCliente().getEmail());
        assertTrue(response.getCliente().getCliente_id().startsWith("CLI_"));
    }

    @Test
    public void testRegistroConCorreoDuplicadoFalla() throws Exception {
        RegistroClienteDTO dto1 = new RegistroClienteDTO(
                "CLI_DUP_1",
                "Pedro",
                "Perez",
                "pedro@test.com",
                "Password123*",
                null,
                null
        );
        authService.registrar(dto1);

        RegistroClienteDTO dto2 = new RegistroClienteDTO(
                "CLI_DUP_2",
                "Pedro Segundo",
                "Perez",
                "pedro@test.com",
                "Password123*",
                null,
                null
        );

        assertThrows(ConflictException.class, () -> authService.registrar(dto2));
    }

    @Test
    public void testRegistroPasswordCortoFalla() {
        RegistroClienteDTO dto = new RegistroClienteDTO(
                null,
                "Juan",
                "Ruiz",
                "juan@test.com",
                "123", // menos de 6 caracteres
                null,
                null
        );

        assertThrows(ValidationException.class, () -> authService.registrar(dto));
    }

    @Test
    public void testLoginExitoso() throws Exception {
        RegistroClienteDTO reg = new RegistroClienteDTO(
                "CLI_LOGIN_OK",
                "Sofia",
                "Mendoza",
                "sofia@test.com",
                "SuperPassword123*",
                "+573155556677",
                ""
        );
        authService.registrar(reg);

        AuthResponseDTO loginRes = authService.login(new LoginDTO("sofia@test.com", "SuperPassword123*"));

        assertNotNull(loginRes);
        assertNotNull(loginRes.getToken());
        assertEquals("CLI_LOGIN_OK", loginRes.getCliente().getCliente_id());
    }

    @Test
    public void testLoginPasswordErroneoFalla() throws Exception {
        RegistroClienteDTO reg = new RegistroClienteDTO(
                "CLI_LOGIN_BAD",
                "Felipe",
                "Castro",
                "felipe@test.com",
                "PasswordReal123*",
                null,
                null
        );
        authService.registrar(reg);

        assertThrows(UnauthorizedException.class, () -> {
            authService.login(new LoginDTO("felipe@test.com", "WrongPassword999*"));
        });
    }

    @Test
    public void testLoginUsuarioInexistenteFalla() {
        assertThrows(UnauthorizedException.class, () -> {
            authService.login(new LoginDTO("no.existe@email.com", "Cualquiera123*"));
        });
    }

    @Test
    public void testObtenerClienteAutenticadoYLogout() throws Exception {
        RegistroClienteDTO reg = new RegistroClienteDTO(
                "CLI_ME_TEST",
                "Lucia",
                "Vargas",
                "lucia@test.com",
                "Password123*",
                null,
                null
        );
        AuthResponseDTO regRes = authService.registrar(reg);

        Cliente authCliente = authService.obtenerClienteAutenticado("Bearer " + regRes.getToken());
        assertEquals("CLI_ME_TEST", authCliente.getCliente_id());
        assertEquals("Lucia", authCliente.getNombre());

        authService.cerrarSesion("Bearer " + regRes.getToken());
        assertThrows(UnauthorizedException.class, () -> authService.obtenerClienteAutenticado("Bearer " + regRes.getToken()));
    }
}
