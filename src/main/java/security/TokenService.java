package security;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import exception.UnauthorizedException;
import model.Cliente;

public class TokenService {

    private static final long DURACION_SEGUNDOS = 86400L; // 24 horas
    private static final SecureRandom RANDOM = new SecureRandom();

    public static class SesionCliente {
        private final String token;
        private final String clienteId;
        private final String nombre;
        private final String apellido;
        private final String email;
        private final String rol;
        private final Instant fechaCreacion;
        private final Instant fechaExpiracion;

        public SesionCliente(String token, String clienteId, String nombre, String apellido, String email, String rol, Instant fechaCreacion, Instant fechaExpiracion) {
            this.token = token;
            this.clienteId = clienteId;
            this.nombre = nombre;
            this.apellido = apellido;
            this.email = email;
            this.rol = rol;
            this.fechaCreacion = fechaCreacion;
            this.fechaExpiracion = fechaExpiracion;
        }

        public String getToken() { return token; }
        public String getClienteId() { return clienteId; }
        public String getNombre() { return nombre; }
        public String getApellido() { return apellido; }
        public String getEmail() { return email; }
        public String getRol() { return rol; }
        public Instant getFechaCreacion() { return fechaCreacion; }
        public Instant getFechaExpiracion() { return fechaExpiracion; }

        public boolean isExpirada() {
            return Instant.now().isAfter(fechaExpiracion);
        }
    }

    private final Map<String, SesionCliente> sesiones = new ConcurrentHashMap<>();

    public SesionCliente crearSesion(Cliente cliente) {
        if (cliente == null || cliente.getCliente_id() == null) {
            throw new IllegalArgumentException("Cliente inválido para creación de sesión.");
        }

        byte[] tokenBytes = new byte[32];
        RANDOM.nextBytes(tokenBytes);
        String token = "ctk_" + Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

        Instant ahora = Instant.now();
        Instant expira = ahora.plusSeconds(DURACION_SEGUNDOS);

        SesionCliente sesion = new SesionCliente(
                token,
                cliente.getCliente_id(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getEmail(),
                cliente.getRol() != null ? cliente.getRol() : "CLIENTE",
                ahora,
                expira
        );

        sesiones.put(token, sesion);
        return sesion;
    }

    public SesionCliente validarToken(String rawToken) {
        if (rawToken == null || rawToken.trim().isEmpty()) {
            throw new UnauthorizedException("Se requiere token de autenticación (Bearer token).");
        }

        String token = rawToken.trim();
        if (token.toLowerCase().startsWith("bearer ")) {
            token = token.substring(7).trim();
        }

        SesionCliente sesion = sesiones.get(token);
        if (sesion == null) {
            throw new UnauthorizedException("Token de autenticación no válido o expirado.");
        }

        if (sesion.isExpirada()) {
            sesiones.remove(token);
            throw new UnauthorizedException("La sesión ha expirado. Por favor inicie sesión nuevamente.");
        }

        return sesion;
    }

    public void cerrarSesion(String rawToken) {
        if (rawToken == null) return;
        String token = rawToken.trim();
        if (token.toLowerCase().startsWith("bearer ")) {
            token = token.substring(7).trim();
        }
        sesiones.remove(token);
    }

    public void limpiarSesionesExpiradas() {
        Instant ahora = Instant.now();
        sesiones.entrySet().removeIf(entry -> entry.getValue().getFechaExpiracion().isBefore(ahora));
    }

    public void reiniciar() {
        sesiones.clear();
    }
}
