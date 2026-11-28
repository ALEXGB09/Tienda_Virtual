package model.dto;

import java.util.ArrayList;
import java.util.List;

public class ClientePedidoDTO {
    private String direccion_envio;
    private String producto_id;
    private Integer cantidad;
    private List<ItemPedidoDTO> detalles = new ArrayList<>();

    public ClientePedidoDTO() {}

    public ClientePedidoDTO(String direccion_envio, List<ItemPedidoDTO> detalles) {
        this.direccion_envio = direccion_envio;
        this.detalles = detalles;
    }

    public String getDireccion_envio() { return direccion_envio; }
    public void setDireccion_envio(String direccion_envio) { this.direccion_envio = direccion_envio; }

    public String getProducto_id() { return producto_id; }
    public void setProducto_id(String producto_id) { this.producto_id = producto_id; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public List<ItemPedidoDTO> getDetalles() { return detalles; }
    public void setDetalles(List<ItemPedidoDTO> detalles) { this.detalles = detalles; }

    public static class ItemPedidoDTO {
        private String producto_id;
        private int cantidad = 1;

        public ItemPedidoDTO() {}

        public ItemPedidoDTO(String producto_id, int cantidad) {
            this.producto_id = producto_id;
            this.cantidad = cantidad;
        }

        public String getProducto_id() { return producto_id; }
        public void setProducto_id(String producto_id) { this.producto_id = producto_id; }

        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    }
}
