package security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exception.UnauthorizedException;
import model.Cliente;

public class TokenServiceTest {

    private TokenService tokenService;
    private Cliente clientePrueba;

    @BeforeEach
    public void setUp() {
        tokenService = new TokenService();
        clientePrueba = new Cliente("CLI_TEST_01", "Ana", "Gomez", "ana.gomez@test.com", "+573001112233", "2026-11-27", "hash", "CLIENTE");
    }

    @Test
    public void testCrearSesionYValidarToken() {
        TokenService.SesionCliente sesion = tokenService.crearSesion(clientePrueba);

        assertNotNull(sesion);
        assertNotNull(sesion.getToken());
        assertTrue(sesion.getToken().startsWith("ctk_"));
        assertEquals("CLI_TEST_01", sesion.getClienteId());
        assertEquals("ana.gomez@test.com", sesion.getEmail());

        TokenService.SesionCliente validada = tokenService.validarToken(sesion.getToken());
        assertEquals(sesion.getToken(), validada.getToken());
        assertEquals("Ana", validada.getNombre());
    }

    @Test
    public void testValidarConPrefijoBearer() {
        TokenService.SesionCliente sesion = tokenService.crearSesion(clientePrueba);
        TokenService.SesionCliente validada = tokenService.validarToken("Bearer " + sesion.getToken());

        assertEquals(sesion.getClienteId(), validada.getClienteId());
    }

    @Test
    public void testTokenInvalidoLanzaUnauthorized() {
        assertThrows(UnauthorizedException.class, () -> tokenService.validarToken("ctk_token_fantasma_invalido"));
        assertThrows(UnauthorizedException.class, () -> tokenService.validarToken(null));
        assertThrows(UnauthorizedException.class, () -> tokenService.validarToken(""));
    }

    @Test
    public void testCerrarSesionInvalidaToken() {
        TokenService.SesionCliente sesion = tokenService.crearSesion(clientePrueba);
        assertNotNull(tokenService.validarToken(sesion.getToken()));

        tokenService.cerrarSesion(sesion.getToken());
        assertThrows(UnauthorizedException.class, () -> tokenService.validarToken(sesion.getToken()));
    }
}
