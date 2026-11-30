# Agripac S.A. - Sistema de pedidos de compra (Semana 1 / Unidad 1)

Asociación objeto-relacional con **Java + JPA/Hibernate + PostgreSQL**.
Negocio: Agripac S.A. (insumos agrícolas).

## Avance de esta semana

- Configuración del proyecto Maven y de la unidad de persistencia `agripacPU` (`persistence.xml`).
- Entidades: `Cliente`, `Producto`, `PedidoCompra`, `DetallePedido`.
- Relaciones: `PedidoCompra` muchos a uno con `Cliente`; `PedidoCompra` uno a muchos con `DetallePedido` (cascade ALL).
- **CRUD completo de PedidoCompra** (`PedidoDAO`) con menú por consola.

## Requisitos

- JDK 11 o superior y Maven 3.8+
- PostgreSQL (por defecto en `localhost:5432`)

## Base de datos

1. Crea la base de datos vacía (Hibernate crea las tablas solo, con `hbm2ddl.auto=update`):

   ```sql
   CREATE DATABASE agripac;
   ```

2. Ajusta usuario y contraseña en `src/main/resources/META-INF/persistence.xml`
   (por defecto `postgres` / `postgres`).

## Ejecutar

```bash
mvn compile exec:java
```

La primera vez el sistema carga datos de prueba automáticamente.

