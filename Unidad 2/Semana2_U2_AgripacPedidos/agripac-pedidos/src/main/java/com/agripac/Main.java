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

public class Main {

    private static final PedidoDAO pedidoDAO = new PedidoDAO();
    private static final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private static final ConsultaDAO consultaDAO = new ConsultaDAO();

    public static void main(String[] args) {
        DataSeeder.sembrar();
        int opcion;
        do {
            System.out.println("\n===== AGRIPAC S.A. - PEDIDOS DE COMPRA (Semana 2) =====");
            System.out.println("1. Crear pedido");
            System.out.println("2. Listar pedidos");
            System.out.println("3. Actualizar estado de un pedido");
            System.out.println("4. Eliminar pedido");
            System.out.println("5. Consulta JPQL: pedidos por estado (JOIN FETCH)");
            System.out.println("0. Salir");
            opcion = Consola.entero("Opción: ");
            try {
                switch (opcion) {
                    case 1: crear(); break;
                    case 2: listar(); break;
                    case 3: actualizar(); break;
                    case 4: eliminar(); break;
                    case 5: consultaPorEstado(); break;
                    case 0: break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (opcion != 0);
        JPAUtil.cerrar();
    }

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
        System.out.println("1. PENDIENTE  2. APROBADO  3. ANULADO");
        int e = Consola.entero("Nuevo estado: ");
        String estado = e == 1 ? PedidoCompra.PENDIENTE : e == 2 ? PedidoCompra.APROBADO : PedidoCompra.ANULADO;
        pedidoDAO.actualizarEstado(id, estado);
        System.out.println("Estado actualizado a " + estado);
    }

    private static void eliminar() {
        listar();
        Long id = Consola.largo("ID del pedido a eliminar: ");
        pedidoDAO.eliminar(id);
        System.out.println("Pedido eliminado (con sus detalles).");
    }

    private static void consultaPorEstado() {
        System.out.println("1. PENDIENTE  2. APROBADO  3. ANULADO");
        int e = Consola.entero("Estado a consultar: ");
        String estado = e == 1 ? PedidoCompra.PENDIENTE : e == 2 ? PedidoCompra.APROBADO : PedidoCompra.ANULADO;
        java.util.List<PedidoCompra> lista = consultaDAO.pedidosPorEstadoConDetalles(estado);
        if (lista.isEmpty()) {
            System.out.println("No hay pedidos en estado " + estado);
        }
        for (PedidoCompra p : lista) {
            System.out.println(p.resumen());
            System.out.print(p.detalleTexto());
        }
    }
}
