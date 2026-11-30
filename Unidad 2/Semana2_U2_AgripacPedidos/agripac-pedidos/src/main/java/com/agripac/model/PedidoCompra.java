package com.agripac.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido_compra")
public class PedidoCompra {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String APROBADO = "APROBADO";
    public static final String ANULADO = "ANULADO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    // Bloqueo optimista: si dos usuarios editan el mismo pedido, el segundo en guardar recibe un conflicto
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    public PedidoCompra() {}

    public PedidoCompra(Cliente cliente, LocalDate fecha, String estado) {
        this.cliente = cliente;
        this.fecha = fecha;
        this.estado = estado;
    }

    /** Callback del ciclo de vida: se ejecuta justo antes del INSERT. */
    @PrePersist
    void antesDePersistir() {
        if (fecha == null) fecha = LocalDate.now();
        if (estado == null) estado = PENDIENTE;
        calcularTotal();
    }

    /** Mantiene sincronizados ambos lados de la relación. */
    public void agregarDetalle(DetallePedido detalle) {
        detalle.setPedido(this);
        detalles.add(detalle);
        calcularTotal();
    }

    public void calcularTotal() {
        BigDecimal suma = BigDecimal.ZERO;
        for (DetallePedido d : detalles) {
            suma = suma.add(d.getSubtotal());
        }
        this.total = suma;
    }

    public String resumen() {
        return String.format("Pedido #%d | %s | %-9s | Cliente: %s | Total: $%s",
                id, fecha, estado, cliente.getNombre(), total);
    }

    public String detalleTexto() {
        StringBuilder sb = new StringBuilder();
        for (DetallePedido d : detalles) {
            sb.append(String.format("     - %s x%d @ $%s%n",
                    d.getProducto().getNombre(), d.getCantidad(), d.getPrecioUnitario()));
        }
        return sb.toString();
    }

    public Long getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public BigDecimal getTotal() { return total; }
    public Long getVersion() { return version; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public List<DetallePedido> getDetalles() { return detalles; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PedidoCompra)) return false;
        PedidoCompra otro = (PedidoCompra) o;
        return id != null && id.equals(otro.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
