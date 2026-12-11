# Bellianno

Aplicación web de gestión de una tienda de ropa (Bellianno) hecha con Spring Boot 4, Spring Data JPA, Thymeleaf y MariaDB.
Desde la aplicación se gestiona el catálogo de productos y sus categorías, y se consultan los pedidos y los clientes.

## 1. Dominio

La entidad principal es **Producto**, que pertenece a una **Categoria**. Los **Clientes** hacen **Pedidos**, y cada pedido lleva uno o varios productos.

| Entidad | Atributos principales | Relaciones |
|---|---|---|
| Categoria | id, nombre (único), descripcion | 1:N con Producto (`@OneToMany(mappedBy = "categoria")`, sin `CascadeType.REMOVE`) |
| Producto | id, nombre, talla, color, precio, stock, estado, imagenUrl | N:1 con Categoria (`@ManyToOne(fetch = LAZY)`, `@JoinColumn(name = "categoria_id")`) y N:M con Pedido |
| Cliente | id, nombre, email (único), telefono | 1:N con Pedido |
| Pedido | id, fecha, estado, total | N:1 con Cliente (`LAZY`) y N:M con Producto (`@JoinTable(name = "pedido_producto")`) |

Enums guardados con `@Enumerated(EnumType.STRING)`:

- `EstadoProducto`: DISPONIBLE, AGOTADO, DESCATALOGADO
- `EstadoPedido`: PENDIENTE, PAGADO, ENVIADO, ENTREGADO

```
Categoria 1 ──── N Producto N ──── M Pedido N ──── 1 Cliente
                          (pedido_producto)
```

## 2. Base de datos y arranque

### Script SQL

Solo hay que crear la base de datos vacía. Las tablas las crea Hibernate con `ddl-auto=update` y los datos los carga `DatosIniciales` (un `CommandLineRunner`) la primera vez.

```sql
CREATE DATABASE Bellianno CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Opcional: un usuario propio para la aplicación en vez de root
CREATE USER 'bellianno_user'@'localhost' IDENTIFIED BY 'cambia_esta_contraseña';
GRANT ALL PRIVILEGES ON Bellianno.* TO 'bellianno_user'@'localhost';
FLUSH PRIVILEGES;
```

### Variables de entorno

En `application.properties` no hay ninguna contraseña, la conexión se lee de estas variables:

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:mariadb://localhost:3306/Bellianno` |
| `DB_USERNAME` | `bellianno_user` |
| `DB_PASSWORD` | la contraseña del usuario |

En IntelliJ las pongo en *Run > Edit Configurations > Environment variables*:

```
DB_URL=jdbc:mariadb://localhost:3306/Bellianno;DB_USERNAME=bellianno_user;DB_PASSWORD=...
```

Desde la terminal:

```bash
export DB_URL=jdbc:mariadb://localhost:3306/Bellianno
export DB_USERNAME=bellianno_user
export DB_PASSWORD=...
./mvnw spring-boot:run
```

La aplicación arranca en http://localhost:8080 (la raíz redirige a `/productos`).

### Configuración

| Propiedad | Para qué |
|---|---|
| `spring.jpa.hibernate.ddl-auto=update` | Crea las tablas que faltan sin borrar datos |
| `spring.jpa.open-in-view=false` | La sesión de Hibernate se cierra al salir del servicio, la vista no puede cargar relaciones LAZY |
| `spring.jpa.show-sql=true` | Muestra en consola el SQL que genera Hibernate |

Requisitos: Java 23, MariaDB o MySQL (yo he usado MariaDB 10.4 de XAMPP).

## 3. Rutas

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/` | Redirige a `/productos` |
| GET | `/productos` | Listado paginado (8 por página) con búsqueda por texto, filtro por categoría y ordenación |
| GET | `/productos/nuevo` | Formulario de alta |
| POST | `/productos` | Guarda el producto nuevo (valida y redirige) |
| GET | `/productos/{id}/editar` | Formulario de edición relleno (404 si no existe) |
| POST | `/productos/{id}` | Guarda los cambios |
| POST | `/productos/{id}/estado` | Acción rápida de cambio de estado (Disponible, Agotado, Descatalogado) |
| POST | `/productos/{id}/borrar` | Borra el producto |
| GET | `/categorias` | Lista las categorías con su número de productos y formulario de alta |
| POST | `/categorias` | Crea una categoría (nombre obligatorio y sin duplicados) |
| POST | `/categorias/{id}/borrar` | Borra la categoría (409 si tiene productos) |
| GET | `/pedidos` | Listado paginado de pedidos con filtro por estado y email del cliente |
| GET | `/pedidos/{id}` | Detalle del pedido con su cliente y sus productos (404 si no existe) |
| POST | `/pedidos/{id}/estado` | Cambia el estado del pedido |
| GET | `/clientes` | Clientes con su número de pedidos y el total gastado |

Todos los borrados y cambios de estado son formularios POST, y cuando salen bien redirigen (POST/Redirect/GET).

## 4. Capas

```
Navegador ─► controlador ─► servicio ─► repositorio ─► Spring Data JPA ─► Hibernate ─► JDBC (MariaDB)
                 │              │
             vista + DTO    @Transactional
```

| Paquete | Qué hace |
|---|---|
| `controlador` | Recibe la petición, valida los formularios con `@Valid` + `BindingResult`, prepara el `Model` y devuelve la vista. No usa repositorios |
| `servicio` | La lógica de negocio y las transacciones (`@Transactional`). Convierte las entidades a DTO antes de salir, así la vista no toca relaciones LAZY |
| `repositorio` | Interfaces de Spring Data JPA con *Derived Queries* (`findAllByOrderByNombreAsc`, `existsByNombreIgnoreCase`, `existsByEmail`) y consultas `@Query` JPQL con proyección a DTO y `countQuery` |
| `dto` | Formularios de entrada (`ProductoForm`, `CategoriaForm`) y records de salida para las vistas |
| `modelo` | Entidades JPA y enums |
| `excepcion` | `RecursoNoEncontradoException` y `ManejadorGlobalExcepciones` (`@ControllerAdvice`): 404 y 409 |
| `config` | `DatosIniciales`, la precarga de datos |

Las vistas usan un fragmento común (`fragmentos/layout.html`) para el head, la cabecera con el menú y el pie, y los valores se muestran siempre con `th:text`.

### Cómo evito el N+1

- **Productos:** `@Query` con `SELECT new ProductoListadoDto(...)` y `JOIN p.categoria`. Por página salen 1 SELECT + 1 COUNT.
- **Categorías:** `@Query` con `LEFT JOIN` + `COUNT` + `GROUP BY`. Sale 1 consulta para todas.
- **Pedidos:** `@Query` con proyección a DTO y `COUNT` de productos. El detalle usa `JOIN FETCH` y carga pedido, cliente, productos y categorías en 1 consulta.
- **Clientes:** `@Query` con `LEFT JOIN` + `COUNT` + `SUM`. Sale 1 consulta.

### Ordenación

La ordenación del listado de productos la hice con un `<select>` (nombre, precio y stock) en vez de cabeceras clicables, porque el listado son tarjetas y no una tabla. El `<select>` manda el parámetro `sort` dentro del mismo formulario GET que la búsqueda, así que el texto, la categoría y el orden van siempre juntos en la URL, y los enlaces de paginación los mantienen.

## 5. Casos comprobados

Todos estos casos los probé arrancando la aplicación, mirando el SQL en la consola (`show-sql=true`) y las respuestas en las herramientas de red del navegador. Los detalles están en los comentarios `[CHECKLIST DE DEPURACIÓN]` del código.

| Prueba | Resultado |
|---|---|
| Arrancar contra una BD vacía | Se crean las 5 tablas y se cargan 5 categorías, 22 productos, 5 clientes y 6 pedidos ✅ |
| Reiniciar la aplicación | Los datos siguen y la precarga no duplica nada (`count() > 0`) ✅ |
| Navegar entre páginas y ordenar | La paginación mantiene texto, categoría y orden ✅ |
| Alta con errores | Vuelve al formulario con los errores, los datos escritos y los `<select>` rellenos ✅ |
| Editar un producto | Los cambios se guardan y siguen después de reiniciar ✅ |
| Cambio rápido de estado | Cambia en la BD (UPDATE por dirty checking en `@Transactional`) y la tarjeta muestra el nuevo estado ✅ |
| `/productos/9999/editar` y `/pedidos/9999` | HTTP 404 con mi vista `error/404` ✅ |
| Borrar categoría vacía / con productos | La vacía se borra (302), la que tiene productos da HTTP 409 con `error/409` ✅ |
| Consola SQL al listar | 1 SELECT + 1 COUNT por página, sin N+1 ✅ |
| `<script>alert(1)</script>` en un campo | Se muestra como texto, Thymeleaf lo escapa con `th:text` ✅ |
| Categoría con nombre vacío o duplicado ("sudaderas") | Muestra el error y no la crea ✅ |
