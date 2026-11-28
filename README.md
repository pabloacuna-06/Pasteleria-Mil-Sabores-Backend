# Pasteleria Mil Sabores Backend

API REST desarrollada con Spring Boot para administrar productos y categorias.

## Tecnologias

- Java 17
- Spring Boot
- Spring Data JPA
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
```

La autenticacion JWT y los roles se agregaran en la etapa siguiente del proyecto.
