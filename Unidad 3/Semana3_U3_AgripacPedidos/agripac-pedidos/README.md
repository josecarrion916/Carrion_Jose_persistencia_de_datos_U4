# Agripac S.A. - Sistema de pedidos de compra (Semana 3 / Unidad 3)

Diseño y consulta de un modelo ORM con **Java + JPA/Hibernate + PostgreSQL**.
Negocio: Agripac S.A. (insumos agrícolas).

## Entidades (7)

`Cliente`, `DatosFacturacion`, `PedidoCompra`, `DetallePedido`, `Producto`, `Categoria`, `Proveedor`.

## Relaciones

- Uno a uno: `Cliente` - `DatosFacturacion` (cascade ALL).
- Uno a muchos / muchos a uno: `Cliente` - `PedidoCompra`, `PedidoCompra` - `DetallePedido`, `Categoria` - `Producto`, `Producto` - `DetallePedido`.
- Muchos a muchos: `Producto` - `Proveedor` (tabla `producto_proveedor`).

## CRUD

Sobre `PedidoCompra`: opciones 1 a 4 del menú (`PedidoDAO`).

## Consultas JPQL (`ConsultaDAO`)

1. Pedidos pendientes de un cliente en un rango de fechas, **con filtrado, ordenamiento y paginación** (10 por página). Menú opción 6.
2. Productos de una categoría con stock bajo (JOIN, 5 por página). Menú opción 5 - 1.
3. Top 5 clientes con compras aprobadas sobre un monto (SUM, GROUP BY, HAVING). Menú opción 5 - 2.
4. Pedidos por estado con `JOIN FETCH`. Menú opción 5 - 3.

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

> Si ya ejecutaste las semanas anteriores, borra y vuelve a crear la base antes de correr esta versión
> (`DROP SCHEMA public CASCADE; CREATE SCHEMA public;`).
