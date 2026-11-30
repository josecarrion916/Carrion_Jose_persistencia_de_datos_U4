package com.agripac.dao;

import com.agripac.model.PedidoCompra;
import com.agripac.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

/** Consultas JPQL del sistema. */
public class ConsultaDAO {

    /**
     * JPQL con JOIN FETCH: trae pedidos, cliente, detalles y productos en una sola
     * consulta (evita el problema N+1). Usa parámetro nombrado.
     */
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
