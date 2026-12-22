# 3. Implementar Flyway para migraciones de base de datos.

**Fecha:** 2026-09-07
**Estado:** Aceptado

## Contexto
La aplicación BrainForge está construida como un monolito modular bajo **Clean Architecture / Arquitectura Hexagonal** ([ADR-0001](./0001-find-better-architecture.md)) sobre **PostgreSQL 16 con `pgvector`** ([ADR-0002](./0002-use-postgres-pgvector.md)). Todos los dominios del sistema (usuarios y autenticación, catálogo anatómico, gestión académica e IA Tutor/RAG) persisten sobre una base de datos centralizada (`brainforge_db`) dentro de un esquema dedicado (`brainforge`), aprovechando la integridad referencial (`FOREIGN KEY`), índices vectoriales HNSW, vistas y funciones PL/pgSQL.

Necesitamos una herramienta que gestione la evolución y el versionado de este esquema de manera determinista, evitando que el ORM (Hibernate) modifique las tablas automáticamente y garantizando que todos los entornos (desarrollo local, contenedores Docker, pruebas y producción) mantengan exactamente la misma estructura.

## Decisión
Se decidió implementar **Flyway** como única fuente de verdad para las migraciones de base de datos bajo los siguientes lineamientos de diseño:

1. **Esquema unificado (`brainforge`):** Todos los objetos del modelo relacional y la tabla de auditoría `flyway_schema_history` residen en el esquema `brainforge` (mientras que la extensión `vector` se instala en `public`).
2. **Separación por capas de objetos SQL (`src/main/resources/db/migration`):**
   - `V1__esquema_inicial.sql`: Extensión `vector`, tablas base y restricciones de integridad (`PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK`).
   - `V2__indices_funciones.sql`: Índices B-tree, índices únicos parciales, índice vectorial HNSW (`vector_cosine_ops`) y funciones utilitarias de auditoría (`set_updated_at`).
   - `V3__triggers_funciones.sql`: Triggers `updated_at`, funciones de negocio/RAG (`search_tutor_knowledge`, control de acceso, solicitudes docentes), vistas y documentación de tablas (`COMMENT ON TABLE`).
   - `V4+`: Evolución incremental e inmutable del esquema.
3. **Ejecución dual controlada:**
   - **En Docker Compose:** Servicio contenedor dedicado (`flyway/flyway:11.3.4`) que aplica las migraciones antes de que inicie el contenedor `backend` (`service_completed_successfully`), desactivando Flyway dentro del contenedor de la aplicación (`SPRING_FLYWAY_ENABLED=false`).
   - **En desarrollo local (IDE / `bootRun`):** Flyway embebido en Spring Boot (`spring-boot-starter-flyway`) activo por defecto para aplicar migraciones pendientes al arrancar.
4. **Validación estricta con JPA (`ddl-auto: validate`):** Hibernate nunca crea ni modifica tablas; únicamente valida al iniciar que las entidades JPA (`@Entity`) coincidan con el esquema aplicado por Flyway.

## Consecuencias
* **Positivo:** Flyway mantiene un historial trazable y verificado por checksum (`flyway_schema_history`) de cada cambio aplicado al esquema `brainforge`.
* **Positivo:** Al centralizar el modelo en un único esquema gestionado por Flyway, PostgreSQL garantiza la integridad referencial entre dominios mediante claves foráneas y transacciones ACID para todo el DDL.
* **Positivo:** La combinación de Flyway + `ddl-auto: validate` detecta de inmediato cualquier desfase entre las entidades Java y las tablas SQL durante el arranque.
* **Negativo:** Requiere disciplina estricta en el equipo para respetar la regla de inmutabilidad (no editar scripts ya integrados en ramas compartidas y aplicar siempre nuevas versiones `V<n>`).
* **Negativo:** Al compartir un único esquema e historial de migraciones para todo el backend, los desarrolladores deben coordinar la numeración secuencial (`V4`, `V5`, ...) al fusionar ramas paralelas.
