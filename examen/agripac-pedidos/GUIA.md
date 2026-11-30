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

El sistema abre una ventana con tres pestañas.

1. Estructura del proyecto: model, dao, ui, util, persistence.xml (30 s).
2. Pestaña "Pedidos (CRUD)": ver la tabla, Nuevo pedido, Cambiar estado, Eliminar (1,5 min).
3. Pestaña "Consultas JPQL": ejecutar las tres consultas (1,5 min).
4. Pestaña "Filtro, orden y paginación": elegir el cliente Juan Pérez, Buscar y pasar a la página 2 (1 min).
5. Cierre (30 s).

## Capturas para el informe

- Pantalla CRUD: pestaña "Pedidos (CRUD)" con la tabla.
- Pantalla JPQL: pestaña "Consultas JPQL" con una consulta ejecutada.
- Pantalla de filtrado, ordenamiento y paginación: la tercera pestaña mostrando "Página 1 de 2".

## Dónde está cada cosa en el código (para las preguntas)

- Interfaz gráfica: ui/VentanaPrincipal.java (versión por consola: MainConsola.java).
- Entidades y anotaciones: carpeta model.
- persistence.xml: src/main/resources/META-INF.
- EntityManager: JPAUtil.getEntityManager(), usado en cada DAO.
- Consultas JPQL: ConsultaDAO (y listar/buscarPorId en PedidoDAO).
- Relaciones: OneToOne en Cliente/DatosFacturacion, ManyToOne y OneToMany en PedidoCompra/DetallePedido,
  ManyToMany con JoinTable en Producto.
