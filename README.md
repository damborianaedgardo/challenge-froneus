# Challenge Froneus — Microservicio Dinosaurios

Microservicio Spring Boot que implementa un ABM de dinosaurios con **arquitectura hexagonal**, **PostgreSQL**, **RabbitMQ**, un **scheduler** que actualiza estados según fechas, **publicación de eventos** al cambiar el estado, y **tests unitarios y de integración** (integración con **Testcontainers**). Incluye **Dockerfile** y **Docker Compose** para levantar la aplicación y sus dependencias.

Este proyecto está alineado con el **Challenge Froneus — Backend Java Developer** (endpoints, reglas, mensajería, scheduler, tests y entrega en repositorio).

## Cumplimiento del challenge

| Requisito | Descripción |
|-----------|-------------|
| **I. API** | `POST/GET /dinosaur`, `GET/PUT/DELETE /dinosaur/{id}` con validaciones de negocio. |
| **II. Scheduler** | Cada 10 minutos: `ALIVE` → `ENDANGERED` si faltan ≤24 h hasta `extinctionDate`; al llegar `extinctionDate` → `EXTINCT` (cualquier estado previo no extinto). |
| **III. Mensajería** | RabbitMQ: mensaje con `dinosaurId`, `newStatus`, `timestamp` en cola configurada. |
| **IV. Tests** | Unitarios (dominio y casos de uso / adapters); integración de endpoints con PostgreSQL y RabbitMQ reales vía Testcontainers. |
| **V. Repositorio** | Código, Docker y este README; falta **subir a un remoto y compartir el enlace** si aún no lo hiciste. |
| **VI. IA** | Si usaste IA, el repo debe incluir [`ai-usage`](./ai-usage) con `prompts.md` y `ai-explanation.md` (ver más abajo). |

Los puntos **excluyentes** del challenge son **I** y **V**.

## Stack

- Java 17  
- Spring Boot 3.5  
- Spring Web, Validation, Data JPA  
- PostgreSQL (persistencia)  
- RabbitMQ (mensajería)  
- Springdoc OpenAPI (Swagger UI)  
- Testcontainers (tests de integración)  
- Docker y Docker Compose  
- Maven Wrapper  

## Arquitectura

Enfoque hexagonal:

- **`domain`**: modelo y reglas de negocio.  
- **`application`**: casos de uso y puertos (in/out).  
- **`adapter.in`**: REST y scheduler.  
- **`adapter.out`**: JPA y publicación AMQP.  

## Reglas de negocio

- Nombre del dinosaurio **único**.  
- `discoveryDate` debe ser **estrictamente anterior** a `extinctionDate`.  
- Estados válidos: `ALIVE`, `ENDANGERED`, `EXTINCT`.  
- Alta siempre con estado **`ALIVE`**.  
- No se puede **actualizar** un dinosaurio en estado **`EXTINCT`**.  
- Cada transición de estado realizada por el refresco del scheduler **publica** un evento en RabbitMQ.  

## Endpoints

Documentación interactiva (app en marcha):

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`  
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`  

### Crear dinosaurio

`POST /dinosaur` — **201 Created** (header `Location` con el recurso).

```json
{
  "name": "Tyrannosaurus Rex",
  "species": "Theropod",
  "discoveryDate": "1902-01-01T23:59:59",
  "extinctionDate": "2026-12-31T23:59:59",
  "status": "ALIVE"
}
```

### Listar

`GET /dinosaur`

### Obtener por id

`GET /dinosaur/{id}`

### Actualizar

`PUT /dinosaur/{id}`

```json
{
  "name": "Tyrannosaurus Rex Updated",
  "species": "Theropod",
  "discoveryDate": "1902-01-01T23:59:59",
  "extinctionDate": "2026-12-31T23:59:59"
}
```

### Eliminar

`DELETE /dinosaur/{id}` — **204 No Content**

## Mensajería (RabbitMQ)

Al cambiar el estado de un dinosaurio (por el scheduler), se publica un mensaje JSON con esta forma:

```json
{
  "dinosaurId": 1,
  "newStatus": "ENDANGERED",
  "timestamp": "2026-03-31T12:00:00"
}
```

Configuración por defecto (sobrescribible por variables de entorno):

| Concepto | Valor por defecto |
|----------|-------------------|
| Exchange | `dinosaur.status.exchange` |
| Cola | `dinosaur.status.queue` |
| Routing key | `dinosaur.status.changed` |

La cola se enlaza al exchange en el arranque de la aplicación.

## Base de datos en Docker

El servicio `postgres` de Compose monta scripts en `docker/postgres/init/` (esquema y datos opcionales). La aplicación usa `spring.jpa.hibernate.ddl-auto=none` y espera que el esquema exista cuando no se confía en generación automática.

## Ejecución con Docker Compose (recomendado)

Levanta Postgres, RabbitMQ y la aplicación:

```bash
docker compose up --build
```

- API: `http://localhost:8080`  
- RabbitMQ Management: `http://localhost:15672` — usuario / contraseña por defecto: `guest` / `guest`  

## Ejecución local de la app (JVM) con dependencias en Docker

Solo infraestructura:

```bash
docker compose up postgres rabbitmq -d
```

Luego, **definí** al menos `DB_URL` y `RABBITMQ_HOST` apuntando a `localhost` (los valores por defecto en `application.properties` pueden estar orientados a otro entorno):

**Bash**

```bash
export DB_URL=jdbc:postgresql://localhost:5432/dinosaurdb
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export RABBITMQ_HOST=localhost
export RABBITMQ_PORT=5672
./mvnw spring-boot:run
```

**PowerShell (Windows)**

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/dinosaurdb"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
$env:RABBITMQ_HOST="localhost"
$env:RABBITMQ_PORT="5672"
.\mvnw.cmd spring-boot:run
```

## Tests

- **Unitarios:** paquetes que **reflejan** el código de `main` (`domain`, `application`, `adapter`, etc.).  
- **Integración:** [`com.froneus.dinosaur.integration`](src/test/java/com/froneus/dinosaur/integration) — p. ej. `DinosaurEndpointIntegrationTest` con **PostgreSQL y RabbitMQ** reales mediante **Testcontainers**.  

Ejecución:

```bash
./mvnw test
```

```powershell
.\mvnw.cmd test
```

**Requisito:** Docker disponible en la máquina para que los tests de integración con Testcontainers puedan ejecutarse (si no hay Docker, según configuración los tests de integración pueden omitirse o no levantar contenedores).

## Variables de entorno

| Variable | Rol |
|----------|-----|
| `DB_URL` | JDBC URL PostgreSQL |
| `DB_USERNAME` | Usuario BD |
| `DB_PASSWORD` | Contraseña BD |
| `RABBITMQ_HOST` | Host broker |
| `RABBITMQ_PORT` | Puerto AMQP |
| `RABBITMQ_USERNAME` | Usuario RabbitMQ |
| `RABBITMQ_PASSWORD` | Contraseña RabbitMQ |
| `SCHEDULER_ENABLED` | `true`/`false` — activa el scheduler |
| `SCHEDULER_CRON` | Expresión cron (6 campos, por defecto cada 10 minutos) |
| `DINOSAUR_EXCHANGE` | Nombre del exchange |
| `DINOSAUR_QUEUE` | Nombre de la cola |
| `DINOSAUR_ROUTING_KEY` | Routing key |

## Repositorio y entrega

1. Versionar el código con Git.  
2. **Subir** el proyecto a un repositorio remoto (GitHub, GitLab, etc.).  
3. **Compartir** el enlace con quien evalúe el challenge.  

Incluí en el repo: código fuente, `Dockerfile`, `docker-compose.yml` y este `README.md`.

## Uso de IA (punto VI del challenge)

Para cumplir el punto VI, el repositorio incluye la carpeta [`ai-usage`](./ai-usage) con:

- [`prompts.md`](./ai-usage/prompts.md): historial resumido y reformulado de prompts utilizados durante el desarrollo (enfocados en guía, validación y documentación).
- [`ai-explanation.md`](./ai-usage/ai-explanation.md): detalle del uso de IA, criterios de validación humana y explicación del problema de compatibilidad de librerías al incorporar OpenAPI.

