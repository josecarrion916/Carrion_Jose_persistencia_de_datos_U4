package com.agripac.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 100)
    private String correo;

    @Column(length = 20)
    private String telefono;

    // Uno a uno: la llave foránea vive en datos_facturacion.cliente_id
    @OneToOne(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    private DatosFacturacion datosFacturacion;

    // Lado inverso: la llave foránea vive en pedido_compra.cliente_id
    @OneToMany(mappedBy = "cliente")
    private List<PedidoCompra> pedidos = new ArrayList<>();

    public Cliente() {}

    public Cliente(String nombre, String correo, String telefono) {
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public List<PedidoCompra> getPedidos() { return pedidos; }
    public DatosFacturacion getDatosFacturacion() { return datosFacturacion; }

    /** Mantiene sincronizados ambos lados de la relación uno a uno. */
    public void setDatosFacturacion(DatosFacturacion datos) {
        this.datosFacturacion = datos;
        if (datos != null) {
            datos.setCliente(this);
        }
    }

    @Override
    public String toString() {
        return "Cliente #" + id + " - " + nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente)) return false;
        Cliente otro = (Cliente) o;
        return id != null && id.equals(otro.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
