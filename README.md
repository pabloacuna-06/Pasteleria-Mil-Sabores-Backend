# Pasteleria Mil Sabores Backend

API REST desarrollada con Spring Boot para administrar productos, usuarios y ordenes.

## Tecnologias

- Java 17
- Spring Boot
- Spring Data JPA
- Spring Security, BCrypt y JWT
- MySQL
- Swagger
- Maven

## Ejecutar la base de datos

Con Docker instalado:

```bash
docker compose up -d
```

La configuracion por defecto utiliza:

- Base de datos: `pasteleria_db`
- Usuario: `root`
- Clave: `root`
- Puerto: `3307`

## Ejecutar el backend

Para crear las cuentas internas sin guardar claves en el proyecto, definir las variables que se necesiten en la misma terminal:

```powershell
$env:ADMIN_EMAIL="correo-administrador"
$env:ADMIN_PASSWORD="clave-administrador"
$env:VENDEDOR_EMAIL="correo-vendedor"
$env:VENDEDOR_PASSWORD="clave-vendedor"
```

El registro publico siempre crea usuarios con rol `CLIENTE`.

```bash
mvn spring-boot:run
```

El backend queda disponible en `http://localhost:8080`.

Swagger queda disponible en:

```text
http://localhost:8080/swagger-ui.html
```

## Endpoints principales

```text
GET    /api/v1/productos
GET    /api/v1/productos/{id}
GET    /api/v1/productos/codigo/{codigo}
POST   /api/v1/productos
PUT    /api/v1/productos/{id}
DELETE /api/v1/productos/{id}

GET    /api/v1/categorias
GET    /api/v1/categorias/{id}
POST   /api/v1/categorias
PUT    /api/v1/categorias/{id}
DELETE /api/v1/categorias/{id}

POST   /api/v1/auth/registro
POST   /api/v1/auth/login
GET    /api/v1/usuarios/yo

POST   /api/v1/ordenes
GET    /api/v1/ordenes/mias
GET    /api/v1/ordenes
PATCH  /api/v1/ordenes/{id}/estado
```

Los listados de productos y categorias son publicos. Las operaciones de escritura y revision de ordenes se protegen segun los roles `ADMINISTRADOR`, `VENDEDOR` y `CLIENTE`.

## Pruebas

```bash
mvn test
```

Las pruebas usan H2 y no modifican la base MySQL local.
