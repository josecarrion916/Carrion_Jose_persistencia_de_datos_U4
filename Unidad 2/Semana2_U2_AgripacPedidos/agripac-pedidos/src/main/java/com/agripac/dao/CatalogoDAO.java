package com.agripac.dao;

import com.agripac.model.Cliente;
import com.agripac.model.Producto;
import com.agripac.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

/** Listados simples de clientes y productos para elegir IDs en el menú. */
public class CatalogoDAO {

    public List<Cliente> clientes() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cliente c ORDER BY c.id", Cliente.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Producto> productos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Producto p ORDER BY p.id", Producto.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }
}
