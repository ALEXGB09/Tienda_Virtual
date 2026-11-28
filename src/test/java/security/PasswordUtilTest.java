package security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class PasswordUtilTest {

    @Test
    public void testHashYVerificacionExitosa() {
        String pass = "MiPasswordSeguro123*";
        String hash = PasswordUtil.hashPassword(pass);

        assertNotNull(hash);
        assertTrue(hash.startsWith("PBKDF2$65536$"));
        assertTrue(PasswordUtil.verificarPassword(pass, hash));
    }

    @Test
    public void testContrasenaIncorrectaFalla() {
        String pass = "CorrectPassword123";
        String hash = PasswordUtil.hashPassword(pass);

        assertFalse(PasswordUtil.verificarPassword("WrongPassword123", hash));
    }

    @Test
    public void testSaltsDiferentesParaMismaContrasena() {
        String pass = "MismaContrasena123";
        String hash1 = PasswordUtil.hashPassword(pass);
        String hash2 = PasswordUtil.hashPassword(pass);

        assertNotEquals(hash1, hash2);
        assertTrue(PasswordUtil.verificarPassword(pass, hash1));
        assertTrue(PasswordUtil.verificarPassword(pass, hash2));
    }

    @Test
    public void testPasswordNuloOVacio() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(""));
        assertFalse(PasswordUtil.verificarPassword(null, "hash"));
        assertFalse(PasswordUtil.verificarPassword("pass", null));
    }
}
