# Registro de prompts (resumido y reformulado)

## 1) Estructura de proyecto y arquitectura

**Prompt (reformulado):**  
"Sugerime una estructura base en Spring Boot con capas separadas para dominio, aplicacion y adaptadores, manteniendo casos de uso desacoplados de frameworks."

**Resultado aplicado:**  
Se uso como referencia para ordenar paquetes y puertos, adaptado manualmente al modelo de dinosaurios y reglas del challenge.

## 2) Reglas de negocio en el dominio

**Prompt (reformulado):**  
"Ayudame a validar reglas de negocio de fechas y estado inicial en una entidad de dominio, evitando logica de infraestructura."

**Resultado aplicado:**  
Se implementaron validaciones de fechas y estado inicial en la capa de dominio con ajustes manuales y tests.

## 3) Endpoints y manejo de errores

**Prompt (reformulado):**  
"Que recomendaciones hay para exponer CRUD REST en Spring con DTOs, validaciones y respuestas de error consistentes?"

**Resultado aplicado:**  
Se utilizaron lineamientos para DTOs y `@ControllerAdvice`, con adaptacion propia de codigos HTTP y mensajes.

## 4) Scheduler y transiciones de estado

**Prompt (reformulado):**  
"Como modelar un proceso programado que actualice estados segun ventanas de tiempo y publique eventos sin acoplarse al controlador?"

**Resultado aplicado:**  
Se implemento un scheduler en adapter in que invoca caso de uso de aplicacion para refresco de estados.

## 5) Mensajeria RabbitMQ

**Prompt (reformulado):**  
"Buenas practicas para publicar eventos de cambio de estado en RabbitMQ con exchange, queue y routing key configurables."

**Resultado aplicado:**  
Se aplico configuracion externalizada y publicacion de eventos JSON en cada transicion por scheduler.

## 6) Tests unitarios e integracion

**Prompt (reformulado):**  
"Que estrategia de tests conviene para un microservicio con dominio, servicios de aplicacion y endpoints, incluyendo integracion con PostgreSQL y RabbitMQ?"

**Resultado aplicado:**  
Se combinaron tests unitarios por capa y test de integracion con Testcontainers.

## 7) Documentacion OpenAPI

**Prompt (reformulado):**  
"Como agregar Swagger/OpenAPI en Spring Boot 3 y documentar endpoints sin romper compatibilidad de dependencias?"

**Resultado aplicado:**  
Se agrego `springdoc-openapi-starter-webmvc-ui` version alineada con Spring Boot 3.5.x, tras resolver incompatibilidades de versiones iniciales.

## 8) README y entrega final

**Prompt (reformulado):**  
"Ayudame a ordenar un README tecnico para challenge, con secciones de ejecucion, variables de entorno, pruebas y cumplimiento de requisitos."

**Resultado aplicado:**  
Se uso como base de estructura. El contenido final fue revisado y ajustado manualmente para reflejar el comportamiento real del proyecto.
