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

            Categoria agroquimicos = new Categoria("Agroquímicos");
            Categoria semillas = new Categoria("Semillas");
            Categoria fertilizantes = new Categoria("Fertilizantes");
            Categoria saludAnimal = new Categoria("Salud animal");
            em.persist(agroquimicos);
            em.persist(semillas);
            em.persist(fertilizantes);
            em.persist(saludAnimal);

            Producto urea = new Producto("Urea 50 kg", new BigDecimal("38.50"), 15, fertilizantes);
            Producto npk = new Producto("NPK 15-15-15 50 kg", new BigDecimal("42.00"), 8, fertilizantes);
            Producto abono = new Producto("Abono orgánico 25 kg", new BigDecimal("18.75"), 60, fertilizantes);
            Producto glifosato = new Producto("Glifosato 1 L", new BigDecimal("12.40"), 45, agroquimicos);
            Producto mancozeb = new Producto("Mancozeb 1 kg", new BigDecimal("15.90"), 12, agroquimicos);
            Producto maiz = new Producto("Semilla de maíz híbrido 5 kg", new BigDecimal("55.00"), 30, semillas);
            Producto arroz = new Producto("Semilla de arroz 5 kg", new BigDecimal("48.00"), 18, semillas);
            Producto ivermectina = new Producto("Ivermectina 100 ml", new BigDecimal("9.80"), 25, saludAnimal);
            for (Producto p : new Producto[]{urea, npk, abono, glifosato, mancozeb, maiz, arroz, ivermectina}) {
                em.persist(p);
            }

            Cliente juan = new Cliente("Juan Pérez", "juan.perez@correo.com", "0991112233");
            Cliente maria = new Cliente("María Torres", "maria.torres@correo.com", "0984445566");
            em.persist(juan);
            em.persist(maria);

            pedido(em, maria, 3, PedidoCompra.APROBADO, urea, 8, npk, 6);
            pedido(em, juan, 2, PedidoCompra.PENDIENTE, glifosato, 10, null, 0);
            pedido(em, juan, 6, PedidoCompra.PENDIENTE, maiz, 4, mancozeb, 3);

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
