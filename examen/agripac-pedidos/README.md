# Agripac S.A. - Sistema de pedidos de compra (Semana 3 / Unidad 3)

Diseño y consulta de un modelo ORM con **Java + JPA/Hibernate + PostgreSQL**.
Negocio: Agripac S.A. (insumos agrícolas).

## Interfaz

Ventana Swing con tres pestañas: CRUD de pedidos, consultas JPQL y filtrado/orden/paginación (`ui/VentanaPrincipal.java`). La versión por consola sigue disponible en `MainConsola`.

## Entidades (7)

`Cliente`, `DatosFacturacion`, `PedidoCompra`, `DetallePedido`, `Producto`, `Categoria`, `Proveedor`.

## Relaciones

- Uno a uno: `Cliente` - `DatosFacturacion` (cascade ALL).
- Uno a muchos / muchos a uno: `Cliente` - `PedidoCompra`, `PedidoCompra` - `DetallePedido`, `Categoria` - `Producto`, `Producto` - `DetallePedido`.
- Muchos a muchos: `Producto` - `Proveedor` (tabla `producto_proveedor`).

## CRUD

Sobre `PedidoCompra`: pestaña "Pedidos (CRUD)" (`PedidoDAO`).

## Consultas JPQL (`ConsultaDAO`)

1. Pedidos pendientes de un cliente en un rango de fechas, **con filtrado, ordenamiento y paginación** (10 por página). Pestaña "Filtro, orden y paginación".
2. Productos de una categoría con stock bajo (JOIN, 5 por página). Pestaña "Consultas JPQL", consulta 1.
3. Top 5 clientes con compras aprobadas sobre un monto (SUM, GROUP BY, HAVING). Pestaña "Consultas JPQL", consulta 2.
4. Pedidos por estado con `JOIN FETCH`. Pestaña "Consultas JPQL", consulta 3.

## Requisitos

- JDK 11 o superior y Maven 3.8+ (o NetBeans)
- No necesitas instalar ninguna base de datos: usa H2, una base relacional que se guarda en el archivo `data/agripac.mv.db` del proyecto.

## Ejecutar

```bash
mvn compile exec:java
```

La primera vez el sistema crea las tablas y carga datos de prueba automáticamente.
Para reiniciar los datos, borra la carpeta `data`.

> Para usar PostgreSQL en su lugar, cambia la dependencia `h2` por `org.postgresql:postgresql:42.7.3`
> en el `pom.xml` y las propiedades `jakarta.persistence.jdbc.*` en `persistence.xml`.
