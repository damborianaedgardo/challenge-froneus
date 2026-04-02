# Explicacion del uso de IA

## Alcance del uso

La IA se uso como asistente tecnico para:

- proponer estructura inicial de capas (dominio, aplicacion, adaptadores);
- revisar reglas de negocio y casos borde;
- sugerir patrones de testing (unitario e integracion);
- ordenar la documentacion final (`README` y carpeta `ai-usage`).

La implementacion concreta, integracion entre componentes, correccion de errores y decisiones finales de diseno se realizaron manualmente.

## Criterios de control y validacion humana

Para evitar depender de salidas "copiar/pegar", se aplico este flujo:

1. tomar sugerencias de IA como borrador;
2. adaptar al contexto exacto del challenge;
3. contrastar contra requisitos funcionales y no funcionales;
4. validar con compilacion y tests;
5. descartar respuestas que no respetaran reglas de negocio o arquitectura definida.

## Que se descarto

Se descartaron propuestas de IA que:

- mezclaban logica de negocio con controladores o repositorios;
- sugerian respuestas HTTP no alineadas al challenge;
- omitian validaciones clave (fechas, estado `EXTINCT`, nombre unico);
- proponian configuraciones de librerias no compatibles con la version efectiva de Spring Boot.

## Problema de compatibilidad al agregar OpenAPI

Al incorporar documentacion OpenAPI/Swagger hubo un problema de compatibilidad de dependencias: versiones de `springdoc` no alineadas con la rama de Spring Boot 3.5.x provocaban errores en arranque o conflictos de clases.

La resolucion fue:

- usar el artefacto recomendado para Spring MVC moderno:  
  `org.springdoc:springdoc-openapi-starter-webmvc-ui`;
- fijar una version compatible con el stack del proyecto (`2.8.16`);
- evitar mezclar artefactos legacy de Springfox o modulos viejos de Springdoc;
- verificar endpoints de documentacion (`/v3/api-docs` y `/swagger-ui.html`) tras compilar y ejecutar.

Con esto se restablecio la compatibilidad y la documentacion quedo operativa sin impactar la arquitectura ni los tests existentes.
