package vista;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import api.RestServer;

import controller.ClienteAuthController;
import controller.ClienteController;
import controller.ClientePortalController;
import controller.ProductoController;
import controller.StockController;
import controller.VentaController;

import data_access.dao.ClienteDAO;
import data_access.dao.PedidoDAO;
import data_access.dao.ProductoDAO;
import data_access.dao.StockDAO;

import data_access.impl.ClienteDAOJpa;
import data_access.impl.PedidoDAOJpa;
import data_access.impl.ProductoDAOJdbc;
import data_access.impl.StockDAOJdbc;

import data_access.jpa.JPAUtil;

import exception.ResourceNotFoundException;

import model.Cliente;
import model.DetallePedido;
import model.Pedido;
import model.Producto;
import model.Stock;

import model.dto.AuthResponseDTO;
import model.dto.ClientePerfilDTO;
import model.dto.LoginDTO;
import model.dto.RegistroClienteDTO;

import service.ClienteService;

public class VistaMain {

    private static final Scanner scan = new Scanner(System.in);

    private static ProductoDAO productoDAO;
    private static StockDAO stockDAO;
    private static ClienteDAO clienteDAO;
    private static PedidoDAO pedidoDAO;

    private static ProductoController productoController;
    private static StockController stockController;
    private static ClienteController clienteController;
    private static VentaController ventaController;

    private static ClienteAuthController authController;
    private static ClientePortalController portalController;

    private static RestServer restServer;

    private static String tokenClienteActual = null;
    private static String nombreClienteActual = null;

    public static void main(String[] args) {
        try {
            productoDAO = new ProductoDAOJdbc();
            stockDAO = new StockDAOJdbc();
            clienteDAO = new ClienteDAOJpa();
            pedidoDAO = new PedidoDAOJpa();

            productoController = new ProductoController(productoDAO, stockDAO);
            stockController = new StockController(stockDAO);
            clienteController = new ClienteController(new ClienteService(clienteDAO));
            ventaController = new VentaController(
                    pedidoDAO, stockDAO, productoDAO, clienteDAO
            );

            restServer = new RestServer(
                    8080, productoDAO, stockDAO, clienteDAO, pedidoDAO
            );

            authController = restServer.getClienteAuthController();
            portalController = restServer.getClientePortalController();

            restServer.start();

        } catch (Exception e) {
            System.out.println("Error al iniciar el sistema: " + e.getMessage());
            return;
        }

        byte opc;

        do {
            opc = menu();

            switch (opc) {
                case 1:
                    listarProductos();
                    break;

                case 2:
                    registrarProducto();
                    break;

                case 3:
                    consultarStock();
                    break;

                case 4:
                    procesarVenta();
                    break;

                case 5:
                    listarVentas();
                    break;

                case 6:
                    portalClientes();
                    break;

                case 7:
                    System.out.println("Cerrando la aplicación...");
                    restServer.stop();
                    JPAUtil.cerrar();
                    break;

                default:
                    System.out.println("Opción no válida.");
            }

        } while (opc != 7);
    }

    private static byte menu() {
        System.out.println("\n==========================================");
        System.out.println("             TIENDA VIRTUAL");
        System.out.println("==========================================");
        System.out.println("[MÓDULO ADMINISTRATIVO]");
        System.out.println("1. Listar catálogo de productos");
        System.out.println("2. Registrar nuevo producto");
        System.out.println("3. Consultar inventario disponible");
        System.out.println("4. Realizar una venta");
        System.out.println("5. Ver historial de ventas");
        System.out.println("------------------------------------------");
        System.out.println("[MÓDULO PORTAL DE CLIENTES]");
        System.out.println("6. Portal de Clientes");
        System.out.println("7. Salir");
        System.out.print("Seleccione una opción: ");

        try {
            byte opc = scan.nextByte();
            scan.nextLine();
            return opc;

        } catch (Exception e) {
            scan.nextLine();
            return 0;
        }
    }

    // ==========================================
    // MÓDULO ADMINISTRATIVO
    // ==========================================

    private static void listarProductos() {
        System.out.println("\nCATÁLOGO DE PRODUCTOS");

        try {
            List<Producto> lista = productoController.listarProductos();

            if (lista.isEmpty()) {
                System.out.println("No hay productos registrados.");
                return;
            }

            for (Producto p : lista) {
                System.out.println(
                        "• [ID: " + p.getProducto_id() + "] "
                        + p.getNombre()
                        + " | Precio: $" + p.getPrecio_base()
                        + " | Activo: " + (p.isEstado_activo() ? "Sí" : "No")
                        + " | Descripción: " + p.getDescripcion()
                );
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void registrarProducto() {
        System.out.println("\nREGISTRAR NUEVO PRODUCTO");

        try {
            System.out.print("ID del producto (ej: PROD005): ");
            String id = scan.nextLine().trim();

            System.out.print("Nombre del producto: ");
            String nombre = scan.nextLine().trim();

            System.out.print("Descripción: ");
            String desc = scan.nextLine().trim();

            System.out.print("Precio base: ");
            double precio = scan.nextDouble();

            System.out.print("Cantidad inicial disponible: ");
            int cantidad = scan.nextInt();

            System.out.print("Mínimo de alerta para inventario: ");
            int minimo = scan.nextInt();
            scan.nextLine();

            Producto p = new Producto(id, nombre, desc, precio, true);

            if (productoController.crearProducto(p, cantidad, minimo)) {
                System.out.println(
                        "Producto guardado exitosamente en el catálogo e inventario."
                );
            }

        } catch (Exception e) {
            System.out.println("Error al registrar producto: " + e.getMessage());

            if (scan.hasNextLine()) {
                scan.nextLine();
            }
        }
    }

    private static void consultarStock() {
        System.out.println("\nINVENTARIO DISPONIBLE");

        try {
            List<Stock> stockList = stockController.listarStock();

            if (stockList.isEmpty()) {
                System.out.println("No hay existencias registradas.");
                return;
            }

            for (Stock s : stockList) {
                Producto p = productoController.buscarPorId(s.getProducto_id());

                String nombreProd = (p != null)
                        ? p.getNombre()
                        : "Desconocido";

                System.out.println(
                        "• [Inventario ID: " + s.getStock_id() + "] "
                        + "Producto: " + nombreProd
                        + " (ID: " + s.getProducto_id() + ")"
                        + " | Disponible: " + s.getCantidad_disponible()
                        + " | Mínimo: " + s.getStock_minimo()
                        + " | Última actualización: " + s.getUltima_actualizacion()
                );
            }

        } catch (Exception e) {
            System.out.println("Error al consultar inventario: " + e.getMessage());
        }
    }

    private static void procesarVenta() {
        System.out.println("\nREGISTRO DE VENTA");

        try {
            System.out.print("ID del cliente (ej: CLI001): ");
            String clienteId = scan.nextLine().trim();

            try {
                clienteController.buscarCliente(clienteId);

            } catch (ResourceNotFoundException e) {
                System.out.println(
                        "El cliente no existe. Registrando cliente automáticamente..."
                );

                Cliente nuevoCliente = new Cliente(
                        clienteId,
                        "Cliente",
                        "Invitado",
                        clienteId + "@tienda.com",
                        "0000000",
                        LocalDate.now().toString()
                );

                clienteController.registrarCliente(nuevoCliente);
                System.out.println("Cliente registrado correctamente.");
            }

            System.out.print("ID de producto a comprar (ej: PROD001): ");
            String prodId = scan.nextLine().trim();

            System.out.print("Cantidad a comprar: ");
            int cantidad = scan.nextInt();
            scan.nextLine();

            System.out.print("Dirección de envío: ");
            String dirEnvio = scan.nextLine().trim();

            List<DetallePedido> detalles = new ArrayList<>();
            detalles.add(new DetallePedido(null, null, prodId, cantidad, 0.0));

            Pedido pedido = ventaController.procesarVenta(
                    clienteId, dirEnvio, detalles
            );

            System.out.println("\nVENTA REGISTRADA EXITOSAMENTE");
            System.out.println("ID Pedido:     " + pedido.getPedido_id());
            System.out.println("Monto Total:   $" + pedido.getMonto_total());
            System.out.println("Estado Venta:  " + pedido.getEstado());

            System.out.println(
                    "-> El inventario del producto " + prodId
                    + " se ha descontado automáticamente en "
                    + cantidad + " unidades."
            );

        } catch (Exception e) {
            System.out.println("Error al procesar la venta: " + e.getMessage());
        }
    }

    private static void listarVentas() {
        System.out.println("\nHISTORIAL DE VENTAS");

        try {
            List<Pedido> pedidos = ventaController.listarVentas();

            if (pedidos.isEmpty()) {
                System.out.println("No hay ventas registradas aún.");
                return;
            }

            for (Pedido p : pedidos) {
                System.out.println(
                        "• [Pedido: " + p.getPedido_id() + "] "
                        + "Cliente: " + p.getCliente_id()
                        + " | Fecha: " + p.getFecha_pedido()
                        + " | Dirección: " + p.getDireccion_envio()
                        + " | Estado: " + p.getEstado()
                        + " | Total: $" + p.getMonto_total()
                );
            }

        } catch (Exception e) {
            System.out.println("Error al listar ventas: " + e.getMessage());
        }
    }

    // ==========================================
    // PORTAL DE CLIENTES
    // ==========================================

    private static void portalClientes() {
        if (authController == null || portalController == null) {
            System.out.println("Controladores de cliente no disponibles.");
            return;
        }

        boolean volver = false;

        while (!volver) {
            System.out.println("\n==========================================");

            if (tokenClienteActual == null) {
                System.out.println("       PORTAL DE CLIENTES (Sin sesión)");
                System.out.println("==========================================");
                System.out.println("1. Iniciar sesión");
                System.out.println("2. Registrarse como nuevo cliente");
                System.out.println("3. Consultar catálogo de productos");
                System.out.println("4. Volver al menú principal");
                System.out.print("Seleccione una opción: ");

                String opc = scan.nextLine().trim();

                switch (opc) {
                    case "1":
                        loginCliente();
                        break;

                    case "2":
                        registrarClientePortal();
                        break;

                    case "3":
                        consultarCatalogoCliente();
                        break;

                    case "4":
                        volver = true;
                        break;

                    default:
                        System.out.println("Opción no válida.");
                }

            } else {
                System.out.println("  PORTAL DE CLIENTES - " + nombreClienteActual);
                System.out.println("==========================================");
                System.out.println("1. Consultar catálogo de productos disponibles");
                System.out.println("2. Realizar un nuevo pedido");
                System.out.println("3. Consultar mis pedidos");
                System.out.println("4. Ver mi información de perfil");
                System.out.println("5. Cerrar sesión");
                System.out.println("6. Volver al menú principal");
                System.out.print("Seleccione una opción: ");

                String opc = scan.nextLine().trim();

                switch (opc) {
                    case "1":
                        consultarCatalogoCliente();
                        break;

                    case "2":
                        realizarPedidoCliente();
                        break;

                    case "3":
                        consultarMisPedidos();
                        break;

                    case "4":
                        verPerfilCliente();
                        break;

                    case "5":
                        cerrarSesionCliente();
                        break;

                    case "6":
                        volver = true;
                        break;

                    default:
                        System.out.println("Opción no válida.");
                }
            }
        }
    }

    private static void loginCliente() {
        System.out.println("\n--- INICIAR SESIÓN (CLIENTE) ---");

        try {
            System.out.print("Correo electrónico: ");
            String email = scan.nextLine().trim();

            System.out.print("Contraseña: ");
            String password = scan.nextLine().trim();

            AuthResponseDTO res = authController.login(
                    new LoginDTO(email, password)
            );

            tokenClienteActual = res.getToken();

            nombreClienteActual = res.getCliente().getNombre()
                    + " " + res.getCliente().getApellido();

            System.out.println(
                    "¡Bienvenido/a " + nombreClienteActual
                    + "! Sesión iniciada correctamente."
            );

        } catch (Exception e) {
            System.out.println("Error de autenticación: " + e.getMessage());
        }
    }

    private static void registrarClientePortal() {
        System.out.println("\n--- REGISTRO DE NUEVO CLIENTE ---");

        try {
            System.out.print("Nombre: ");
            String nombre = scan.nextLine().trim();

            System.out.print("Apellido: ");
            String apellido = scan.nextLine().trim();

            System.out.print("Correo electrónico: ");
            String email = scan.nextLine().trim();

            System.out.print("Contraseña (mínimo 6 caracteres): ");
            String password = scan.nextLine().trim();

            System.out.print("Teléfono (opcional): ");
            String telefono = scan.nextLine().trim();

            RegistroClienteDTO dto = new RegistroClienteDTO(
                    null,
                    nombre,
                    apellido,
                    email,
                    password,
                    telefono,
                    ""
            );

            AuthResponseDTO res = authController.registrar(dto);

            tokenClienteActual = res.getToken();

            nombreClienteActual = res.getCliente().getNombre()
                    + " " + res.getCliente().getApellido();

            System.out.println(
                    "¡Registro exitoso! ID asignado: "
                    + res.getCliente().getCliente_id()
            );

            System.out.println(
                    "Sesión iniciada automáticamente como "
                    + nombreClienteActual
            );

        } catch (Exception e) {
            System.out.println("Error en el registro: " + e.getMessage());
        }
    }

    private static void consultarCatalogoCliente() {
        System.out.println("\n--- CATÁLOGO DISPONIBLE PARA COMPRA ---");

        try {
            List<Producto> lista = portalController.listarCatalogoActivo();

            if (lista.isEmpty()) {
                System.out.println("No hay productos disponibles en este momento.");
                return;
            }

            for (Producto p : lista) {
                System.out.println(
                        "• [ID: " + p.getProducto_id() + "] "
                        + p.getNombre()
                        + " | Precio: $" + p.getPrecio_base()
                        + " | Descripción: " + p.getDescripcion()
                );
            }

        } catch (Exception e) {
            System.out.println("Error al consultar catálogo: " + e.getMessage());
        }
    }

    private static void realizarPedidoCliente() {
        System.out.println("\n--- REALIZAR NUEVO PEDIDO ---");

        if (tokenClienteActual == null) {
            System.out.println("Debe iniciar sesión para realizar un pedido.");
            return;
        }

        try {
            System.out.print("ID del producto a comprar (ej: PROD001): ");
            String prodId = scan.nextLine().trim();

            System.out.print("Cantidad: ");
            int cantidad = scan.nextInt();
            scan.nextLine();

            System.out.print("Dirección de envío: ");
            String dir = scan.nextLine().trim();

            List<DetallePedido> detalles = new ArrayList<>();
            detalles.add(new DetallePedido(null, null, prodId, cantidad, 0.0));

            Pedido pedido = portalController.realizarPedido(
                    "Bearer " + tokenClienteActual,
                    dir,
                    detalles
            );

            System.out.println("\n¡PEDIDO CONFIRMADO CON ÉXITO!");
            System.out.println("Número de Pedido: " + pedido.getPedido_id());
            System.out.println(
                    "Cliente:          " + pedido.getCliente_id()
                    + " (" + nombreClienteActual + ")"
            );
            System.out.println("Monto Total:      $" + pedido.getMonto_total());
            System.out.println("Dirección Envío:  " + pedido.getDireccion_envio());
            System.out.println("Estado:           " + pedido.getEstado());

            System.out.println(
                    "-> Se ha descontado el inventario de forma automática y transaccional."
            );

        } catch (Exception e) {
            System.out.println("Error al realizar el pedido: " + e.getMessage());
        }
    }

    private static void consultarMisPedidos() {
        System.out.println("\n--- MIS PEDIDOS REALIZADOS ---");

        if (tokenClienteActual == null) {
            System.out.println("Debe iniciar sesión para ver sus pedidos.");
            return;
        }

        try {
            List<Pedido> misPedidos = portalController.listarMisPedidos(
                    "Bearer " + tokenClienteActual
            );

            if (misPedidos.isEmpty()) {
                System.out.println("Aún no has realizado pedidos.");
                return;
            }

            for (Pedido p : misPedidos) {
                System.out.println(
                        "• [Pedido: " + p.getPedido_id() + "] "
                        + "Fecha: " + p.getFecha_pedido()
                        + " | Total: $" + p.getMonto_total()
                        + " | Estado: " + p.getEstado()
                        + " | Dirección: " + p.getDireccion_envio()
                );

                for (DetallePedido d : p.getDetalles()) {
                    System.out.println(
                            "    - Producto: " + d.getProducto_id()
                            + " x " + d.getCantidad()
                            + " ($" + d.getPrecio_unitario() + " c/u)"
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Error al consultar pedidos: " + e.getMessage());
        }
    }

    private static void verPerfilCliente() {
        System.out.println("\n--- MI INFORMACIÓN DE PERFIL ---");

        if (tokenClienteActual == null) {
            System.out.println("Debe iniciar sesión para ver su perfil.");
            return;
        }

        try {
            ClientePerfilDTO perfil = authController.obtenerPerfil(
                    "Bearer " + tokenClienteActual
            );

            System.out.println("• ID Cliente:       " + perfil.getCliente_id());
            System.out.println(
                    "• Nombre Completo:  "
                    + perfil.getNombre() + " " + perfil.getApellido()
            );
            System.out.println("• Correo:           " + perfil.getEmail());
            System.out.println("• Teléfono:         " + perfil.getTelefono());
            System.out.println("• Fecha Registro:   " + perfil.getFecha_registro());
            System.out.println("• Rol:              " + perfil.getRol());

        } catch (Exception e) {
            System.out.println("Error al consultar perfil: " + e.getMessage());
        }
    }

    private static void cerrarSesionCliente() {
        if (tokenClienteActual != null) {
            authController.cerrarSesion("Bearer " + tokenClienteActual);

            System.out.println(
                    "Sesión de " + nombreClienteActual + " cerrada exitosamente."
            );

            tokenClienteActual = null;
            nombreClienteActual = null;
        }
    }
}
