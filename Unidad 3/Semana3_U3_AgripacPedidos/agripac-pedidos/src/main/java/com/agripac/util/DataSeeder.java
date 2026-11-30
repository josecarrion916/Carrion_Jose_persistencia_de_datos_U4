package com.agripac.util;

import com.agripac.model.*;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Carga datos de prueba la primera vez que se ejecuta el sistema. */
public final class DataSeeder {

    private DataSeeder() {}

    public static void sembrar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery("SELECT COUNT(c) FROM Cliente c", Long.class).getSingleResult();
            if (total > 0) {
                return;
            }
            em.getTransaction().begin();

            // Categorías
            Categoria agroquimicos = new Categoria("Agroquímicos");
            Categoria semillas = new Categoria("Semillas");
            Categoria fertilizantes = new Categoria("Fertilizantes");
            Categoria saludAnimal = new Categoria("Salud animal");
            em.persist(agroquimicos);
            em.persist(semillas);
            em.persist(fertilizantes);
            em.persist(saludAnimal);

            // Proveedores (se guardan antes que los productos que los referencian)
            Proveedor andina = new Proveedor("AgroImport Andina S.A.", "1791234567001");
            Proveedor fertisur = new Proveedor("Fertisur Cía. Ltda.", "0190123456001");
            Proveedor vetagro = new Proveedor("VetAgro Ecuador", "1792345678001");
            em.persist(andina);
            em.persist(fertisur);
            em.persist(vetagro);

            // Productos
            Producto urea = new Producto("Urea 50 kg", new BigDecimal("38.50"), 15, fertilizantes);
            Producto npk = new Producto("NPK 15-15-15 50 kg", new BigDecimal("42.00"), 8, fertilizantes);
            Producto abono = new Producto("Abono orgánico 25 kg", new BigDecimal("18.75"), 60, fertilizantes);
            Producto glifosato = new Producto("Glifosato 1 L", new BigDecimal("12.40"), 45, agroquimicos);
            Producto mancozeb = new Producto("Mancozeb 1 kg", new BigDecimal("15.90"), 12, agroquimicos);
            Producto maiz = new Producto("Semilla de maíz híbrido 5 kg", new BigDecimal("55.00"), 30, semillas);
            Producto arroz = new Producto("Semilla de arroz 5 kg", new BigDecimal("48.00"), 18, semillas);
            Producto ivermectina = new Producto("Ivermectina 100 ml", new BigDecimal("9.80"), 25, saludAnimal);

            urea.agregarProveedor(fertisur);
            npk.agregarProveedor(fertisur);
            npk.agregarProveedor(andina);
            abono.agregarProveedor(fertisur);
            glifosato.agregarProveedor(andina);
            mancozeb.agregarProveedor(andina);
            maiz.agregarProveedor(andina);
            arroz.agregarProveedor(andina);
            ivermectina.agregarProveedor(vetagro);

            Producto[] productos = {urea, npk, abono, glifosato, mancozeb, maiz, arroz, ivermectina};
            for (Producto p : productos) {
                em.persist(p);
            }

            // Clientes con sus datos de facturación (cascade ALL)
            Cliente juan = new Cliente("Juan Pérez", "juan.perez@correo.com", "0991112233");
            juan.setDatosFacturacion(new DatosFacturacion("1712345678001", "Juan Pérez", "Av. 29 de Mayo, Macas"));
            Cliente maria = new Cliente("María Torres", "maria.torres@correo.com", "0984445566");
            maria.setDatosFacturacion(new DatosFacturacion("1809876543001", "María Torres", "Calle Sucre 45, Sucúa"));
            Cliente hacienda = new Cliente("Hacienda El Rosal", "contacto@elrosal.com", "072700100");
            hacienda.setDatosFacturacion(new DatosFacturacion("1790011223001", "Hacienda El Rosal S.A.", "Vía Macas - Riobamba km 12"));
            Cliente agroservicios = new Cliente("Agroservicios Morona", "ventas@agromorona.com", "072700200");
            agroservicios.setDatosFacturacion(new DatosFacturacion("1391234567001", "Agroservicios Morona Cía. Ltda.", "Av. Amazonas y Domingo Comín, Macas"));
            em.persist(juan);
            em.persist(maria);
            em.persist(hacienda);
            em.persist(agroservicios);

            // Pedidos aprobados (alimentan la consulta 3: total > $500)
            pedido(em, hacienda, 20, PedidoCompra.APROBADO, maiz, 12, urea, 10);   // $1045.00
            pedido(em, maria, 15, PedidoCompra.APROBADO, urea, 8, npk, 6);         // $560.00
            pedido(em, agroservicios, 10, PedidoCompra.APROBADO, arroz, 20, null, 0); // $960.00
            pedido(em, juan, 30, PedidoCompra.APROBADO, glifosato, 10, null, 0);   // $124.00 (no supera $500)

            // 12 pedidos pendientes de Juan (alimentan la paginación: 10 por página = 2 páginas)
            Producto[] rotacion = {glifosato, abono, ivermectina, mancozeb};
            for (int i = 1; i <= 12; i++) {
                pedido(em, juan, i * 2, PedidoCompra.PENDIENTE, rotacion[i % rotacion.length], i, null, 0);
            }
            pedido(em, maria, 4, PedidoCompra.PENDIENTE, maiz, 2, ivermectina, 5);
            pedido(em, hacienda, 7, PedidoCompra.ANULADO, npk, 3, null, 0);

            em.getTransaction().commit();
            System.out.println(">> Datos de prueba cargados.");
        } finally {
            em.close();
        }
    }

    private static PedidoCompra pedido(EntityManager em, Cliente c, int diasAtras, String estado,
                                       Producto p1, int q1, Producto p2, int q2) {
        PedidoCompra ped = new PedidoCompra(c, LocalDate.now().minusDays(diasAtras), estado);
        ped.agregarDetalle(new DetallePedido(p1, q1));
        if (p2 != null) {
            ped.agregarDetalle(new DetallePedido(p2, q2));
        }
        em.persist(ped);
        return ped;
    }
}
