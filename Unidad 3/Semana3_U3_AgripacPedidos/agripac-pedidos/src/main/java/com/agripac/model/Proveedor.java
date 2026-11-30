package com.agripac.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "proveedor")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 13)
    private String ruc;

    // Lado inverso del muchos a muchos
    @ManyToMany(mappedBy = "proveedores")
    private Set<Producto> productos = new HashSet<>();

    public Proveedor() {}

    public Proveedor(String nombre, String ruc) {
        this.nombre = nombre;
        this.ruc = ruc;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }
    public Set<Producto> getProductos() { return productos; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Proveedor)) return false;
        Proveedor otro = (Proveedor) o;
        return id != null && id.equals(otro.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Proveedor #" + id + " - " + nombre;
    }
}
