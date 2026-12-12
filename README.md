# Franchises API — Prueba Técnica Backend

API reactiva construida con **Java 21**, **Spring Boot 4.2 (WebFlux)** y **MongoDB** bajo principios de **Clean Architecture**, empaquetada con **Docker** y con aprovisionamiento de base de datos en **MongoDB Atlas** mediante **Terraform**.

## Demo en la nube

- **URL base:** `https://proyectoaccenture.onrender.com`
- **Infraestructura:** Contenedor Docker desplegado en Render + MongoDB Atlas (AWS `us-east-1`).

> Nota: al estar en el plan gratuito de Render, la primera petición después de un periodo de inactividad puede tardar ~50 segundos mientras despierta la instancia.

## Stack tecnológico

- **Lenguaje y Framework:** Java 21, Spring Boot 4.2.0, Spring WebFlux (enrutamiento funcional con `RouterFunction` + `Handler`), Project Reactor (`Mono` / `Flux`)
- **Persistencia:** Spring Data Reactive MongoDB + MongoDB Atlas
- **Validación:** Jakarta Bean Validation
- **Pruebas:** JUnit 5, Mockito, Reactor `StepVerifier` y `WebTestClient`
- **Contenedores e IaC:** Docker (multi-stage build, usuario non-root), Docker Compose, Terraform (`mongodb/mongodbatlas`)

## Arquitectura y decisiones técnicas

El proyecto sigue **Clean Architecture / Arquitectura Hexagonal**, manteniendo la capa `domain` completamente desacoplada de Spring y MongoDB:

```text
src/main/java/com/accenture/franchises/
├── domain/
│   ├── model/         # Records inmutables (Franchise, Branch, Product, BranchTopProduct)
│   ├── port/out/      # Interfaces de salida (puertos de repositorio reactivos)
│   ├── usecase/       # Casos de uso reactivos en Java puro (sin @Service)
│   └── exception/     # Excepciones de negocio (ResourceNotFoundException, DomainValidationException)
└── infrastructure/
    ├── adapter/
    │   ├── in/web/    # RouterFunction, Handler, DTOs de entrada/salida, GlobalErrorFilter
    │   └── out/mongo/ # @Document con índices, ReactiveMongoRepository, Mappers y Adapters
    └── config/        # Inyección de dependencias de casos de uso (@Configuration / @Bean)
```

### Modelado de datos en MongoDB (3 colecciones referenciadas)

En lugar de anidar sucursales y productos dentro de un único documento de franquicia, se optó por **3 colecciones independientes** (`franchises`, `branches`, `products`) relacionadas por ID (`franchiseId` y `branchId`):

- Evita el límite de **16 MB por documento** de MongoDB (*unbounded arrays anti-pattern*) en escenarios de alto volumen.
- Evita contención de escritura en actualizaciones concurrentes de stock.
- Permite aprovechar consultas indexadas y flujos reactivos: `BranchDocument` indexa `franchiseId` y `ProductDocument` define el índice compuesto `{ branchId: 1, stock: -1 }` para resolver el producto con mayor stock por sucursal en tiempo óptimo.

## Endpoints disponibles

| Método | Ruta | Descripción | Código |
|---|---|---|---|
| `POST` | `/api/franchises` | Agregar una nueva franquicia | `201` |
| `PATCH` | `/api/franchises/{franchiseId}/name` | Actualizar nombre de la franquicia | `200` |
| `POST` | `/api/franchises/{franchiseId}/branches` | Agregar una sucursal a una franquicia | `201` |
| `PATCH` | `/api/branches/{branchId}/name` | Actualizar nombre de la sucursal | `200` |
| `POST` | `/api/branches/{branchId}/products` | Agregar un producto a una sucursal | `201` |
| `DELETE` | `/api/branches/{branchId}/products/{productId}` | Eliminar un producto de una sucursal | `204` |
| `PATCH` | `/api/branches/{branchId}/products/{productId}/stock` | Modificar el stock de un producto | `200` |
| `PATCH` | `/api/branches/{branchId}/products/{productId}/name` | Actualizar nombre de un producto | `200` |
| `GET` | `/api/franchises/{franchiseId}/top-products` | Producto con más stock por sucursal de una franquicia | `200` |
| `GET` | `/health` | Estado de la API | `200` |
| `GET` | `/ping` | Respuesta de la API | `200` |

### Ejemplos con `curl`

*(Reemplaza `http://localhost:8080` por `https://proyectoaccenture.onrender.com` para probar en la nube).*

```bash
# 1. Crear franquicia
curl -X POST http://localhost:8080/api/franchises \
  -H "Content-Type: application/json" \
  -d '{"name": "TechStore"}'

# 2. Actualizar nombre de franquicia
curl -X PATCH http://localhost:8080/api/franchises/{franchiseId}/name \
  -H "Content-Type: application/json" \
  -d '{"name": "TechStore Global"}'

# 3. Agregar sucursal a franquicia
curl -X POST http://localhost:8080/api/franchises/{franchiseId}/branches \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Norte"}'

# 4. Actualizar nombre de sucursal
curl -X PATCH http://localhost:8080/api/branches/{branchId}/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Norte VIP"}'

# 5. Agregar producto a sucursal
curl -X POST http://localhost:8080/api/branches/{branchId}/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop", "stock": 50}'

# 6. Modificar stock de producto
curl -X PATCH http://localhost:8080/api/branches/{branchId}/products/{productId}/stock \
  -H "Content-Type: application/json" \
  -d '{"stock": 120}'

# 7. Actualizar nombre de producto
curl -X PATCH http://localhost:8080/api/branches/{branchId}/products/{productId}/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop Pro"}'

# 8. Eliminar producto de sucursal
curl -X DELETE http://localhost:8080/api/branches/{branchId}/products/{productId}

# 9. Producto con más stock por sucursal para una franquicia
curl http://localhost:8080/api/franchises/{franchiseId}/top-products
```

## Cómo ejecutar en entorno local

### Opción 1: Docker Compose (recomendada)

Requisitos: Docker y Docker Compose.

```bash
docker compose up --build
```

Esto levanta MongoDB 7 (`27017`) y la API en `http://localhost:8080`.  
Para detener los contenedores:

```bash
docker compose down
```

### Opción 2: Maven Wrapper (sin Docker)

Requisitos: Java 21+ y una instancia de MongoDB accesible.

```bash
# Linux / macOS
export MONGODB_URI="mongodb://localhost:27017/franchises_db"
./mvnw spring-boot:run

# Windows (PowerShell)
$env:MONGODB_URI="mongodb://localhost:27017/franchises_db"
.\mvnw.cmd spring-boot:run
```

## Ejecutar pruebas unitarias

```bash
# Linux / macOS
./mvnw test

# Windows (PowerShell)
.\mvnw.cmd test
```

La suite cubre casos de uso reactivos (`StepVerifier`), adaptador de persistencia MongoDB y pruebas HTTP de todos los endpoints y manejo de errores (`WebTestClient`).

## Infraestructura como Código (Terraform)

En la carpeta `terraform/` se encuentra la configuración para aprovisionar en **MongoDB Atlas**: proyecto, clúster M0 (AWS `US_EAST_1`), usuario de base de datos y lista de acceso de red.

```bash
cd terraform
cp terraform.tfvars.example terraform.tfvars
# Edita terraform.tfvars con tus credenciales de MongoDB Atlas (archivo ignorado por Git)

terraform init
terraform plan
terraform apply
```

## Flujo de trabajo Git

- `develop` (rama por defecto): integración de features (`feature/*`, `docs/*`) mediante Pull Requests.
- `staging`: pre-producción.
- `release`: producción (conectada al despliegue automático en Render).


## Consideraciones para producción / Mejoras futuras:

- Autenticación y autorización con Spring Security WebFlux + JWT / OAuth2 (se dejó pública esta versión para facilitar la evaluación directa de los endpoints).
- Spring Boot Actuator + OpenTelemetry / Prometheus para observabilidad y métricas.
- OpenAPI / Swagger para documentación interactiva.
- CI/CD con GitHub Actions para correr ./mvnw test automáticamente en cada Pull Request.