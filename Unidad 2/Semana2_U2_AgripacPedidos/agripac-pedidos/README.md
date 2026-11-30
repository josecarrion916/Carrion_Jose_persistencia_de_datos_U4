# Agripac S.A. - Sistema de pedidos de compra (Semana 2 / Unidad 2)

Entidades y unidades de persistencia con **Java + JPA/Hibernate + PostgreSQL**.

## Avance de esta semana (sobre la Semana 1)

- Nueva entidad `Categoria` (uno a muchos con `Producto`).
- `@Version` en `PedidoCompra` (bloqueo optimista) y callback `@PrePersist`.
- `equals()` y `hashCode()` basados en el identificador en todas las entidades.
- Primera consulta JPQL con `JOIN FETCH` y parámetro nombrado (`ConsultaDAO`).
- Datos de prueba ampliados (categorías y pedidos).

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

> Si ya ejecutaste la Semana 1, borra y vuelve a crear la base antes de correr esta versión
> (`DROP SCHEMA public CASCADE; CREATE SCHEMA public;`), porque se agrega la columna `version`.
