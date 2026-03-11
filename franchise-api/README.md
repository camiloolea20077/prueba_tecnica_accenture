# Franchise API

REST API reactiva para gestión de franquicias, sucursales y productos. Desarrollada con **Spring Boot 3** + **Spring WebFlux** + **R2DBC** + **PostgreSQL**.

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| Web | Spring WebFlux (reactivo) |
| Persistencia | Spring Data R2DBC + PostgreSQL |
| Contenedorización | Docker + Docker Compose |
| Lenguaje | Java 17 |
| Build | Maven |
| Tests | JUnit 5 + Mockito + StepVerifier |

## Arquitectura

El proyecto sigue **Clean Architecture** con separación clara de responsabilidades:

```
src/main/java/com/accenture/franchise/
├── domain/
│   ├── model/          # Entidades de dominio puras (sin anotaciones de framework)
│   └── repository/     # Interfaces (puertos de salida)
├── application/
│   ├── dto/            # Objetos de transferencia de datos (request/response)
│   └── usecase/        # Casos de uso / lógica de negocio
├── infrastructure/
│   ├── config/         # Configuración de base de datos
│   └── persistence/
│       ├── entity/     # Entidades R2DBC
│       ├── repository/ # Repositorios Spring Data R2DBC
│       ├── adapter/    # Implementaciones de los puertos de dominio
│       └── mapper/     # Conversión entidad <-> dominio
└── presentation/
    ├── controller/     # Controladores REST
    └── handler/        # Manejo global de excepciones
```

## Requisitos previos

- Java 17+
- Maven 3.9+
- Docker & Docker Compose

## Ejecución local

### Opción 1: Docker Compose (recomendada)

```bash
# Clonar el repositorio
git clone https://github.com/camiloolea20077/prueba_tecnica_accenture
cd franchise-api

# Levantar PostgreSQL + API en un solo comando
docker-compose up --build
```

La API quedará disponible en `http://localhost:8080`.

### Opción 2: Maven + PostgreSQL local

1. Asegúrate de tener PostgreSQL corriendo en `localhost:5432` con una base de datos llamada `franchise_db`.

2. Exporta las variables de entorno (o edita `application.yml`):

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=franchise_db
export DB_USER=postgres
export DB_PASSWORD=postgres
```

3. Ejecuta la aplicación:

```bash
mvn spring-boot:run
```

El esquema de la base de datos se crea automáticamente al iniciar la aplicación.

## Ejecutar tests

```bash
mvn test
```

Los tests unitarios cubren todos los casos de uso con Mockito y `StepVerifier` de Project Reactor. No requieren base de datos.

## Endpoints

Base URL: `http://localhost:8080/api/v1`

### Franquicias

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/franchises` | Crear franquicia |
| `PATCH` | `/franchises/{id}/name` | Actualizar nombre de franquicia |
| `GET` | `/franchises/{id}/top-products` | Producto con más stock por sucursal |

### Sucursales

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/franchises/{franchiseId}/branches` | Agregar sucursal a franquicia |
| `PATCH` | `/franchises/{franchiseId}/branches/{branchId}/name` | Actualizar nombre de sucursal |

### Productos

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/franchises/{franchiseId}/branches/{branchId}/products` | Agregar producto a sucursal |
| `DELETE` | `/franchises/{franchiseId}/branches/{branchId}/products/{productId}` | Eliminar producto |
| `PATCH` | `/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock` | Actualizar stock |
| `PATCH` | `/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name` | Actualizar nombre |

## Ejemplos de uso (curl)

**Crear franquicia:**
```bash
curl -X POST http://localhost:8080/api/v1/franchises \
  -H "Content-Type: application/json" \
  -d '{"name": "Mi Franquicia"}'
```

**Agregar sucursal:**
```bash
curl -X POST http://localhost:8080/api/v1/franchises/1/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Norte"}'
```

**Agregar producto:**
```bash
curl -X POST http://localhost:8080/api/v1/franchises/1/branches/1/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop", "stock": 50}'
```

**Producto con más stock por sucursal:**
```bash
curl http://localhost:8080/api/v1/franchises/1/top-products
```

**Respuesta:**
```json
[
  {
    "branchId": 1,
    "branchName": "Sucursal Norte",
    "productId": 3,
    "productName": "Laptop",
    "stock": 50
  }
]
```

## Variables de entorno

| Variable | Default | Descripción |
|---|---|---|
| `DB_HOST` | `localhost` | Host de PostgreSQL |
| `DB_PORT` | `5432` | Puerto de PostgreSQL |
| `DB_NAME` | `franchise_db` | Nombre de la base de datos |
| `DB_USER` | `postgres` | Usuario |
| `DB_PASSWORD` | `postgres` | Contraseña |
| `SERVER_PORT` | `8080` | Puerto del servidor |
