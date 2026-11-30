package com.agripac.dao;

import com.agripac.model.Cliente;
import com.agripac.model.DetallePedido;
import com.agripac.model.PedidoCompra;
import com.agripac.model.Producto;
import com.agripac.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;

/** CRUD completo sobre la entidad PedidoCompra. */
public class PedidoDAO {

    // ---------- CREATE ----------
    public PedidoCompra crear(Long clienteId, Long productoId, int cantidad) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Cliente cliente = em.find(Cliente.class, clienteId);
            Producto producto = em.find(Producto.class, productoId);
            if (cliente == null || producto == null) {
                throw new IllegalArgumentException("El cliente o el producto no existe.");
            }
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
            }
            if (producto.getStock() < cantidad) {
                throw new IllegalStateException("Stock insuficiente. Disponible: " + producto.getStock());
            }
            PedidoCompra pedido = new PedidoCompra(cliente, LocalDate.now(), PedidoCompra.PENDIENTE);
            pedido.agregarDetalle(new DetallePedido(producto, cantidad));
            producto.setStock(producto.getStock() - cantidad);
            em.persist(pedido); // cascade ALL guarda también los detalles
            em.getTransaction().commit();
            return pedido;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // ---------- READ ----------
    public List<PedidoCompra> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM PedidoCompra p JOIN FETCH p.cliente "
                  + "LEFT JOIN FETCH p.detalles d LEFT JOIN FETCH d.producto "
                  + "ORDER BY p.id", PedidoCompra.class).getResultList();
        } finally {
            em.close();
        }
    }

    public PedidoCompra buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<PedidoCompra> r = em.createQuery(
                    "SELECT p FROM PedidoCompra p JOIN FETCH p.cliente "
                  + "LEFT JOIN FETCH p.detalles d LEFT JOIN FETCH d.producto "
                  + "WHERE p.id = :id", PedidoCompra.class)
                    .setParameter("id", id).getResultList();
            return r.isEmpty() ? null : r.get(0);
        } finally {
            em.close();
        }
    }

    // ---------- UPDATE ----------
    public void actualizarEstado(Long id, String nuevoEstado) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            PedidoCompra pedido = em.find(PedidoCompra.class, id);
            if (pedido == null) {
                throw new IllegalArgumentException("No existe el pedido #" + id);
            }
            boolean anulando = PedidoCompra.ANULADO.equals(nuevoEstado)
                    && !PedidoCompra.ANULADO.equals(pedido.getEstado());
            if (anulando) {
                devolverStock(pedido);
            }
            pedido.setEstado(nuevoEstado); // entidad "managed": se sincroniza en el commit
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // ---------- DELETE ----------
    public void eliminar(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            PedidoCompra pedido = em.find(PedidoCompra.class, id);
            if (pedido == null) {
                throw new IllegalArgumentException("No existe el pedido #" + id);
            }
            if (!PedidoCompra.ANULADO.equals(pedido.getEstado())) {
                devolverStock(pedido);
            }
            em.remove(pedido); // cascade ALL elimina los detalles
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private void devolverStock(PedidoCompra pedido) {
        for (DetallePedido d : pedido.getDetalles()) {
            Producto p = d.getProducto();
            p.setStock(p.getStock() + d.getCantidad());
        }
    }
}
