package com.agripac;

import com.agripac.dao.CatalogoDAO;
import com.agripac.dao.ConsultaDAO;
import com.agripac.dao.PedidoDAO;
import com.agripac.model.Cliente;
import com.agripac.model.PedidoCompra;
import com.agripac.model.Producto;
import com.agripac.util.Consola;
import com.agripac.util.DataSeeder;
import com.agripac.util.JPAUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class MainConsola {

    private static final PedidoDAO pedidoDAO = new PedidoDAO();
    private static final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private static final ConsultaDAO consultaDAO = new ConsultaDAO();

    public static void main(String[] args) {
        DataSeeder.sembrar();
        int opcion;
        do {
            System.out.println("\n===== AGRIPAC S.A. - PEDIDOS DE COMPRA =====");
            System.out.println("--- CRUD de PedidoCompra ---");
            System.out.println("1. Crear pedido");
            System.out.println("2. Listar pedidos");
            System.out.println("3. Actualizar estado de un pedido");
            System.out.println("4. Eliminar pedido");
            System.out.println("--- Consultas JPQL ---");
            System.out.println("5. Consultas JPQL (stock bajo / top clientes / JOIN FETCH)");
            System.out.println("6. Pedidos pendientes de un cliente (filtro + orden + paginación)");
            System.out.println("0. Salir");
            opcion = Consola.entero("Opción: ");
            try {
                switch (opcion) {
                    case 1: crear(); break;
                    case 2: listar(); break;
                    case 3: actualizar(); break;
                    case 4: eliminar(); break;
                    case 5: menuConsultas(); break;
                    case 6: pendientesPaginados(); break;
                    case 0: break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (opcion != 0);
        JPAUtil.cerrar();
    }

    // ===================== CRUD =====================

    private static void crear() {
        System.out.println("--- Clientes ---");
        for (Cliente c : catalogoDAO.clientes()) System.out.println(c);
        Long clienteId = Consola.largo("ID del cliente: ");
        System.out.println("--- Productos ---");
        for (Producto p : catalogoDAO.productos()) System.out.println(p);
        Long productoId = Consola.largo("ID del producto: ");
        int cantidad = Consola.entero("Cantidad: ");
        PedidoCompra p = pedidoDAO.crear(clienteId, productoId, cantidad);
        System.out.println("Pedido creado con ID " + p.getId() + " (total $" + p.getTotal() + ")");
    }

    private static void listar() {
        for (PedidoCompra p : pedidoDAO.listar()) {
            System.out.println(p.resumen());
            System.out.print(p.detalleTexto());
        }
    }

    private static void actualizar() {
        listar();
        Long id = Consola.largo("ID del pedido: ");
        String estado = pedirEstado("Nuevo estado");
        pedidoDAO.actualizarEstado(id, estado);
        System.out.println("Estado actualizado a " + estado);
    }

    private static void eliminar() {
        listar();
        Long id = Consola.largo("ID del pedido a eliminar: ");
        pedidoDAO.eliminar(id);
        System.out.println("Pedido eliminado (con sus detalles).");
    }

    // ===================== CONSULTAS JPQL =====================

    private static void menuConsultas() {
        System.out.println("1. Productos de una categoría con stock bajo (JOIN, 5 por página)");
        System.out.println("2. Top 5 clientes con compras aprobadas sobre un monto (SUM/GROUP BY/HAVING)");
        System.out.println("3. Pedidos por estado con detalles (JOIN FETCH)");
        int op = Consola.entero("Consulta: ");
        switch (op) {
            case 1: stockBajo(); break;
            case 2: topClientes(); break;
            case 3: porEstado(); break;
            default: System.out.println("Opción no válida.");
        }
    }

    private static void stockBajo() {
        String categoria = Consola.texto("Categoría (Agroquímicos, Semillas, Fertilizantes, Salud animal): ");
        int minimo = Consola.entero("Mostrar productos con stock menor a: ");
        int pagina = Consola.entero("Página (1 = primera): ") - 1;
        List<Producto> lista = consultaDAO.productosBajoStock(categoria, minimo, Math.max(pagina, 0));
        if (lista.isEmpty()) {
            System.out.println("Sin resultados.");
        }
        for (Producto p : lista) System.out.println(p);
    }

    private static void topClientes() {
        BigDecimal monto = Consola.decimal("Monto mínimo comprado: ");
        List<Object[]> filas = consultaDAO.topClientes(monto);
        if (filas.isEmpty()) {
            System.out.println("Ningún cliente supera ese monto.");
        }
        int puesto = 1;
        for (Object[] f : filas) {
            System.out.printf("%d. %-25s $%s%n", puesto++, f[0], f[1]);
        }
    }

    private static void porEstado() {
        String estado = pedirEstado("Estado a consultar");
        List<PedidoCompra> lista = consultaDAO.pedidosPorEstadoConDetalles(estado);
        if (lista.isEmpty()) {
            System.out.println("No hay pedidos en estado " + estado);
        }
        for (PedidoCompra p : lista) {
            System.out.println(p.resumen());
            System.out.print(p.detalleTexto());
        }
    }

    /** Filtrado (cliente, estado, rango de fechas) + ordenamiento + paginación. */
    private static void pendientesPaginados() {
        System.out.println("--- Clientes ---");
        for (Cliente c : catalogoDAO.clientes()) System.out.println(c);
        Long clienteId = Consola.largo("ID del cliente: ");
        LocalDate desde = fechaOpcional("Desde", LocalDate.now().minusDays(60));
        LocalDate hasta = fechaOpcional("Hasta", LocalDate.now());

        long total = consultaDAO.contarPendientesDeCliente(clienteId, desde, hasta);
        if (total == 0) {
            System.out.println("Sin pedidos pendientes en ese rango.");
            return;
        }
        int paginas = (int) Math.ceil(total / (double) ConsultaDAO.TAM_PAGINA_PEDIDOS);
        int pagina = 0;
        while (true) {
            List<PedidoCompra> lista = consultaDAO.pendientesDeCliente(clienteId, desde, hasta, pagina);
            System.out.println("--- Página " + (pagina + 1) + " de " + paginas
                    + " (" + total + " pedidos, orden: fecha descendente) ---");
            for (PedidoCompra p : lista) System.out.println(p.resumen());
            String cmd = Consola.texto("[S]iguiente  [A]nterior  [X] volver: ").toLowerCase();
            if (cmd.equals("s") && pagina + 1 < paginas) pagina++;
            else if (cmd.equals("a") && pagina > 0) pagina--;
            else if (cmd.equals("x")) break;
        }
    }

    // ===================== AUXILIARES =====================

    private static String pedirEstado(String mensaje) {
        System.out.println("1. PENDIENTE  2. APROBADO  3. ANULADO");
        int e = Consola.entero(mensaje + ": ");
        return e == 1 ? PedidoCompra.PENDIENTE : e == 2 ? PedidoCompra.APROBADO : PedidoCompra.ANULADO;
    }

    private static LocalDate fechaOpcional(String etiqueta, LocalDate porDefecto) {
        String t = Consola.texto(etiqueta + " (AAAA-MM-DD) [Enter = " + porDefecto + "]: ");
        return t.isEmpty() ? porDefecto : LocalDate.parse(t);
    }
}
