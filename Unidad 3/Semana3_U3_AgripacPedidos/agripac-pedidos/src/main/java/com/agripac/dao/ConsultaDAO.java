package com.agripac.dao;

import com.agripac.model.PedidoCompra;
import com.agripac.model.Producto;
import com.agripac.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Consultas JPQL del sistema (consultan entidades y atributos, no tablas ni columnas). */
public class ConsultaDAO {

    public static final int TAM_PAGINA_PEDIDOS = 10;
    public static final int TAM_PAGINA_PRODUCTOS = 5;

    /**
     * CONSULTA 1 - Filtrado + ordenamiento + paginación.
     * Pedidos pendientes de un cliente dentro de un rango de fechas, del más reciente al
     * más antiguo, 10 por página (setFirstResult / setMaxResults).
     */
    public List<PedidoCompra> pendientesDeCliente(Long clienteId, LocalDate desde,
                                                  LocalDate hasta, int pagina) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<PedidoCompra> q = em.createQuery(
                    "SELECT p FROM PedidoCompra p JOIN FETCH p.cliente "
                  + "WHERE p.cliente.id = :id AND p.estado = 'PENDIENTE' "
                  + "AND p.fecha BETWEEN :desde AND :hasta "
                  + "ORDER BY p.fecha DESC, p.id DESC", PedidoCompra.class);
            q.setParameter("id", clienteId);
            q.setParameter("desde", desde);
            q.setParameter("hasta", hasta);
            q.setFirstResult(pagina * TAM_PAGINA_PEDIDOS);
            q.setMaxResults(TAM_PAGINA_PEDIDOS);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    /** Cuenta los resultados de la consulta 1 para calcular el número de páginas. */
    public long contarPendientesDeCliente(Long clienteId, LocalDate desde, LocalDate hasta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT COUNT(p) FROM PedidoCompra p "
                  + "WHERE p.cliente.id = :id AND p.estado = 'PENDIENTE' "
                  + "AND p.fecha BETWEEN :desde AND :hasta", Long.class)
                    .setParameter("id", clienteId)
                    .setParameter("desde", desde)
                    .setParameter("hasta", hasta)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * CONSULTA 2 - JOIN entre Producto y Categoria.
     * Productos de una categoría con stock menor al mínimo, 5 por página.
     */
    public List<Producto> productosBajoStock(String categoria, int minimo, int pagina) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Producto p JOIN p.categoria c "
                  + "WHERE c.nombre = :cat AND p.stock < :minimo "
                  + "ORDER BY p.stock ASC, p.nombre", Producto.class)
                    .setParameter("cat", categoria)
                    .setParameter("minimo", minimo)
                    .setFirstResult(pagina * TAM_PAGINA_PRODUCTOS)
                    .setMaxResults(TAM_PAGINA_PRODUCTOS)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * CONSULTA 3 - Agregación (SUM, GROUP BY, HAVING).
     * Los cinco clientes con más compras aprobadas por encima de un monto.
     * Cada fila es un Object[]: [0] nombre del cliente, [1] total comprado.
     */
    public List<Object[]> topClientes(BigDecimal monto) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c.nombre, SUM(d.cantidad * d.precioUnitario) "
                  + "FROM Cliente c JOIN c.pedidos p JOIN p.detalles d "
                  + "WHERE p.estado = 'APROBADO' GROUP BY c.nombre "
                  + "HAVING SUM(d.cantidad * d.precioUnitario) > :monto "
                  + "ORDER BY SUM(d.cantidad * d.precioUnitario) DESC", Object[].class)
                    .setParameter("monto", monto)
                    .setMaxResults(5)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** CONSULTA EXTRA (Unidad 2) - JOIN FETCH para evitar el problema N+1. */
    public List<PedidoCompra> pedidosPorEstadoConDetalles(String estado) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<PedidoCompra> q = em.createQuery(
                    "SELECT DISTINCT p FROM PedidoCompra p "
                  + "JOIN FETCH p.cliente "
                  + "JOIN FETCH p.detalles d JOIN FETCH d.producto "
                  + "WHERE p.estado = :estado ORDER BY p.fecha DESC", PedidoCompra.class);
            q.setParameter("estado", estado);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
