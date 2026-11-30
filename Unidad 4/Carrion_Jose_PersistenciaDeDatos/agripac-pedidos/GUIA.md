# Guía de entrega por semanas - Examen práctico Persistencia de Datos (Agripac S.A.)

## Qué trae cada semana (cada ZIP es acumulativo: contiene todo el proyecto hasta esa semana)

### Semana 1 (U1: asociación objeto-relacional)
Archivos nuevos: pom.xml, persistence.xml, JPAUtil, Consola, DataSeeder, Main,
Cliente, Producto, PedidoCompra, DetallePedido, PedidoDAO (CRUD), CatalogoDAO.
Resultado: CRUD de PedidoCompra funcionando por consola.

### Semana 2 (U2: entidades y unidades de persistencia)
Archivos nuevos: Categoria, ConsultaDAO.
Archivos modificados: Producto (categoria), PedidoCompra (@Version, @PrePersist),
equals/hashCode en las entidades, DataSeeder, Main (opción 5), persistence.xml.
Resultado: ciclo de vida, bloqueo optimista y primera consulta JPQL con JOIN FETCH.

### Semana 3 (U3: lenguajes de consulta, versión final del examen)
Archivos nuevos: DatosFacturacion, Proveedor.
Archivos modificados: Cliente (OneToOne), Producto (ManyToMany), ConsultaDAO (3 consultas
de la U3 + paginación), DataSeeder, Main (menú completo), persistence.xml.
Resultado: 7 entidades, todas las relaciones, 3+ consultas JPQL y una con filtrado,
ordenamiento y paginación.

## Subir a GitHub semana por semana

```bash
mkdir agripac-pedidos-jpa && cd agripac-pedidos-jpa
git init && git branch -M main
git remote add origin https://github.com/TU_USUARIO/agripac-pedidos-jpa.git

# Semana 1: extrae Semana1_U1_AgripacPedidos.zip y copia el CONTENIDO de la carpeta agripac-pedidos aquí
git add . && git commit -m "Semana 1 (U1): configuración JPA/Hibernate y CRUD de PedidoCompra"

# Semana 2: extrae Semana2_U2... y copia el contenido encima, reemplazando archivos
git add . && git commit -m "Semana 2 (U2): Categoria, @Version, ciclo de vida y JPQL con JOIN FETCH"

# Semana 3: extrae Semana3_U3... y copia el contenido encima, reemplazando archivos
git add . && git commit -m "Semana 3 (U3): 7 entidades, relaciones y consultas JPQL con paginación"

git push -u origin main
```
Los commits quedan con la fecha en que los hagas.

## Antes de la demo

1. No hace falta instalar base de datos: el proyecto usa H2 (archivo `data/agripac.mv.db`).
2. Ejecuta: `mvn compile exec:java` (o Run en NetBeans).
3. Para reiniciar los datos de prueba, borra la carpeta `data`.

## Guion de la demo (5 minutos)

1. Estructura del proyecto: model, dao, util, persistence.xml (30 s).
2. CRUD (opciones 2, 1, 3, 4): listar, crear, cambiar estado, eliminar (1,5 min).
3. Consultas JPQL (opción 5, las tres) (1,5 min).
4. Filtrado, ordenamiento y paginación (opción 6, cliente 1, usar Enter en las fechas, pasar a la página 2) (1 min).
5. Cierre (30 s).

## Capturas para el informe

- Pantalla CRUD: opción 2 (listar) o el resultado de crear un pedido.
- Pantalla JPQL: opción 5 con la consulta 2 o 3.
- Pantalla de filtrado, ordenamiento y paginación: opción 6 mostrando "Página 1 de 2".

## Dónde está cada cosa en el código (para las preguntas)

- Entidades y anotaciones: carpeta model.
- persistence.xml: src/main/resources/META-INF.
- EntityManager: JPAUtil.getEntityManager(), usado en cada DAO.
- Consultas JPQL: ConsultaDAO (y listar/buscarPorId en PedidoDAO).
- Relaciones: OneToOne en Cliente/DatosFacturacion, ManyToOne y OneToMany en PedidoCompra/DetallePedido,
  ManyToMany con JoinTable en Producto.
