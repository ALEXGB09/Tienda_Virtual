package model.dto;

import model.Cliente;

public class AuthResponseDTO {
    private String token;
    private String token_tipo = "Bearer";
    private long expira_en_segundos = 86400L;
    private ClientePerfilDTO cliente;

    public AuthResponseDTO() {}

    public AuthResponseDTO(String token, Cliente cliente) {
        this.token = token;
        this.cliente = new ClientePerfilDTO(
                cliente.getCliente_id(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getEmail(),
                cliente.getTelefono(),
                cliente.getFecha_registro(),
                cliente.getRol()
        );
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getToken_tipo() { return token_tipo; }
    public void setToken_tipo(String token_tipo) { this.token_tipo = token_tipo; }

    public long getExpira_en_segundos() { return expira_en_segundos; }
    public void setExpira_en_segundos(long expira_en_segundos) { this.expira_en_segundos = expira_en_segundos; }

    public ClientePerfilDTO getCliente() { return cliente; }
    public void setCliente(ClientePerfilDTO cliente) { this.cliente = cliente; }
}
