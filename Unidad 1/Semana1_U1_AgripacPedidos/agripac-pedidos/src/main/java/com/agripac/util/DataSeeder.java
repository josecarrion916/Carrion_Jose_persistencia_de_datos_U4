package com.agripac.util;

import com.agripac.model.Cliente;
import com.agripac.model.Producto;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;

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
            em.persist(new Cliente("Juan Pérez", "juan.perez@correo.com", "0991112233"));
            em.persist(new Cliente("María Torres", "maria.torres@correo.com", "0984445566"));
            em.persist(new Producto("Urea 50 kg", new BigDecimal("38.50"), 40));
            em.persist(new Producto("Glifosato 1 L", new BigDecimal("12.40"), 60));
            em.persist(new Producto("Semilla de maíz híbrido 5 kg", new BigDecimal("55.00"), 30));
            em.getTransaction().commit();
            System.out.println(">> Datos de prueba cargados.");
        } finally {
            em.close();
        }
    }
}
