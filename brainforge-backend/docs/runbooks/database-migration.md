# Runbook: Migraciones de Base de Datos con Flyway

| Campo                     | Valor                                                                                                                        |
|---------------------------|------------------------------------------------------------------------------------------------------------------------------|
| **Sistema**               | BrainForge Backend (`BrainForge_BackEnd`)                                                                                    |
| **Componente**            | PostgreSQL 16 + pgvector · Flyway 11.3.4                                                                                     |
| **Tipo de documento**     | Runbook operativo y guía de desarrollo                                                                                       |
| **Audiencia**             | Desarrolladores backend, DevOps, revisores de PR                                                                             |
| **Estado**                | Vigente                                                                                                                      |
| **Última revisión**       | 2026-10-19                                                                                                                   |
| **Documentos relacionados** | [ADR-0001 Clean Architecture](../adr/0001-find-better-architecture.md) · [ADR-0002 PostgreSQL + pgvector](../adr/0002-use-postgres-pgvector.md) · [ADR-0003 Flyway](../adr/0003-implement-flyway-migration.md) · [Entorno local](./local-setup.md) |

---

## Tabla de contenidos

1. [Propósito y alcance](#1-propósito-y-alcance)
2. [Arquitectura de persistencia](#2-arquitectura-de-persistencia)
3. [Mecanismos de ejecución de migraciones](#3-mecanismos-de-ejecución-de-migraciones)
4. [Referencia de configuración](#4-referencia-de-configuración)
5. [Inventario de migraciones](#5-inventario-de-migraciones)
6. [Convenciones de nombrado y ubicación](#6-convenciones-de-nombrado-y-ubicación)
7. [Estándares de escritura de scripts SQL](#7-estándares-de-escritura-de-scripts-sql)
8. [Flujo de trabajo del desarrollador](#8-flujo-de-trabajo-del-desarrollador)
9. [Regla de inmutabilidad](#9-regla-de-inmutabilidad)
10. [Procedimientos operativos](#10-procedimientos-operativos)
11. [Despliegue en entornos compartidos](#11-despliegue-en-entornos-compartidos)
12. [Estrategia de reversión (rollback)](#12-estrategia-de-reversión-rollback)
13. [Resolución de problemas](#13-resolución-de-problemas)
14. [Checklist de revisión de PR](#14-checklist-de-revisión-de-pr)
15. [Historial de cambios del documento](#15-historial-de-cambios-del-documento)

---

## 1. Propósito y alcance

Este documento define **cómo se versiona, se escribe, se aplica y se diagnostica** la evolución del esquema de base de datos de BrainForge mediante [Flyway](https://documentation.red-gate.com/flyway).

**Incluye:**

- La arquitectura de persistencia del proyecto y los dos mecanismos de ejecución de migraciones disponibles.
- Convenciones obligatorias de nombrado, estilo SQL y control de versiones.
- Procedimientos paso a paso para operaciones habituales (aplicar, inspeccionar, reiniciar, reparar).
- Catálogo de errores frecuentes con causa raíz y solución.

**No incluye:** el diseño funcional del modelo de datos (ver comentarios `COMMENT ON TABLE` en `V3`) ni la configuración general del entorno (ver [local-setup.md](./local-setup.md)).

> [!IMPORTANT]
> Flyway es la **única fuente de verdad** del esquema. Hibernate está configurado con `ddl-auto: validate`, por lo que únicamente verifica al arrancar que las entidades JPA coincidan con las tablas existentes y **nunca** crea ni modifica objetos de base de datos. Cualquier cambio estructural (tablas, columnas, índices, funciones, vistas, triggers, datos maestros) debe llegar a la base de datos exclusivamente a través de un script de migración versionado.

---

## 2. Arquitectura de persistencia

### 2.1 Topología

BrainForge se implementa como **un monolito modular bajo Arquitectura Hexagonal** (ver [ADR-0001](../adr/0001-find-better-architecture.md)) que persiste en **una base de datos centralizada con un esquema dedicado** (ver [ADR-0002](../adr/0002-use-postgres-pgvector.md) y [ADR-0003](../adr/0003-implement-flyway-migration.md)):

| Elemento                 | Valor                                       | Origen                                  |
|--------------------------|---------------------------------------------|-----------------------------------------|
| Motor                    | PostgreSQL 16                               | Imagen `pgvector/pgvector:pg16`         |
| Base de datos            | `brainforge_db`                             | `docker-compose.yaml` → `POSTGRES_DB`   |
| Esquema de aplicación    | `brainforge`                                | `flyway.default-schema` / `-defaultSchema` |
| Esquema de extensiones   | `public` (extensión `vector`)               | `V1__esquema_inicial.sql`               |
| Tabla de historial       | `brainforge.flyway_schema_history`          | Creada automáticamente por Flyway       |
| Puerto (desde el host)   | `localhost:5434`                            | Mapeo `5434:5432`                       |
| Puerto (red de Compose)  | `db:5432`                                   | Red `brainforge_network`                |
| Volumen persistente      | `pgdata_brainforge_volume` (`pgdata_atm`)   | `docker-compose.yaml`                   |
| Scripts de migración     | `src/main/resources/db/migration/`          | Repositorio                             |

```mermaid
flowchart LR
    subgraph Repo["Repositorio"]
        SQL["src/main/resources/db/migration/V*.sql"]
    end
    subgraph Compose["Docker Compose · brainforge_network"]
        FW["flyway (CLI)<br/>flyway/flyway:11.3.4"]
        DB[("db · PostgreSQL 16 + pgvector<br/>brainforge_db")]
        BE["backend · Spring Boot<br/>SPRING_FLYWAY_ENABLED=false<br/>ddl-auto=validate"]
    end
    SQL -- "bind mount → /flyway/sql" --> FW
    FW -- "1. migrate (JDBC db:5432)" --> DB
    FW -. "2. service_completed_successfully" .-> BE
    BE -- "3. JPA / Hibernate (validate)" --> DB
```

### 2.2 Alineación con ADR-0001, ADR-0002 y ADR-0003

La estrategia de persistencia y migraciones responde a las tres decisiones arquitectónicas del proyecto:

1. **[ADR-0001 (Clean Architecture / Hexagonal)](../adr/0001-find-better-architecture.md):** El dominio (`domain/model`) permanece libre de anotaciones de base de datos, mientras que el adaptador de persistencia (`infrastructure/out/persistence`) mapea las entidades JPA contra el esquema `brainforge`.
2. **[ADR-0002 (PostgreSQL + pgvector)](../adr/0002-use-postgres-pgvector.md):** Conviven en la misma instancia las tablas transaccionales del negocio y los vectores de *embeddings* (`vector(768)`) para la búsqueda semántica del IA Tutor.
3. **[ADR-0003 (Migraciones con Flyway)](../adr/0003-implement-flyway-migration.md):** Todos los dominios del monolito comparten el esquema `brainforge`, lo que permite garantizar integridad referencial mediante `FOREIGN KEY` entre dominios (p. ej. `courses.created_by → users.id` o `tutor_knowledge.structure_id → anatomical_structures.id`), delegando el control de versiones a Flyway y la verificación en tiempo de arranque a Hibernate (`ddl-auto: validate`).

---

## 3. Mecanismos de ejecución de migraciones

El proyecto cuenta con dos vías operativas y mutuamente excluyentes según el modo de ejecución para evitar colisiones:

| Vía | Cuándo se usa | Estado actual |
|-----|---------------|---------------|
| **A. Contenedor Flyway CLI** (`flyway` en Compose) | `docker compose up` / `docker compose run --rm flyway` | **Operativa** – vía predeterminada en Docker (`SPRING_FLYWAY_ENABLED=false` en `backend`) |
| **B. Flyway embebido en Spring Boot** (`spring.flyway.*`) | `./gradlew bootRun` desde el IDE o terminal local | **Operativa** – vía automática en desarrollo local (`SPRING_FLYWAY_ENABLED=true` por defecto) |

### 3.1 Vía A — Contenedor Flyway CLI (Docker Compose)

Definido en [`docker-compose.yaml`](../../docker-compose.yaml):

```yaml
flyway:
  image: flyway/flyway:11.3.4
  container_name: brainforge_flyway_service
  command: -url=jdbc:postgresql://db:5432/brainforge_db -user=${DB_USER} -password=${DB_PASSWORD}
           -connectRetries=60 -defaultSchema=brainforge -createSchemas=true migrate
  volumes:
    - ./src/main/resources/db/migration:/flyway/sql
  depends_on:
    db:
      condition: service_healthy
```

Comportamiento:

1. Espera a que `db` supere su *healthcheck* (`pg_isready`).
2. Lee los scripts directamente del repositorio mediante *bind mount* (no requiere recompilar la imagen del backend).
3. Crea el esquema `brainforge` si no existe y aplica las migraciones **pendientes** en orden de versión.
4. Finaliza con código `0` (éxito) o distinto de `0` (error) y el contenedor queda detenido.
5. El contenedor `backend` declara `depends_on.flyway.condition: service_completed_successfully` y `SPRING_FLYWAY_ENABLED=false`, por lo que espera a que `flyway` termine con éxito antes de arrancar y validar el esquema con Hibernate (`ddl-auto=validate`).

Cada `docker compose up -d` vuelve a arrancar el contenedor `flyway`; si no hay migraciones pendientes, la ejecución es un *no-op*.

### 3.2 Vía B — Flyway embebido en Spring Boot (desarrollo local)

Configurado mediante `org.springframework.boot:spring-boot-starter-flyway` y `org.flywaydb:flyway-database-postgresql` en [`build.gradle.kts`](../../build.gradle.kts), junto con las propiedades `spring.flyway.*` en [`application.yaml`](../../src/main/resources/application.yaml).

Cuando ejecutas el backend directamente desde el IDE o por línea de comandos fuera de Docker:

```bash
docker compose up -d db             # levanta únicamente PostgreSQL + pgvector
./gradlew bootRun                   # Flyway embebido aplica migraciones pendientes y luego Hibernate valida el esquema
```

Comportamiento:

1. `spring.flyway.enabled` toma su valor por defecto `true` (`${SPRING_FLYWAY_ENABLED:true}`).
2. Antes de inicializar el `EntityManagerFactory` de JPA, Spring Boot ejecuta Flyway contra `DB_URL` (`jdbc:postgresql://localhost:5434/brainforge_db`) leyendo `classpath:db/migration`.
3. Una vez aplicadas las migraciones pendientes, Hibernate ejecuta la validación del esquema (`ddl-auto: validate`).

> [!TIP]
> Si prefieres validar o probar un script SQL antes de compilar y arrancar toda la aplicación Spring Boot, puedes seguir ejecutando `docker compose run --rm flyway` en cualquier momento.

---

## 4. Referencia de configuración

### 4.1 Propiedades de Spring Boot (`application.yaml`)

| Propiedad | Valor | Propósito | Observación |
|-----------|-------|-----------|-------------|
| `spring.jpa.hibernate.ddl-auto` | `validate` | Verifica que las entidades JPA coincidan con el esquema | Falla en el arranque si falta alguna tabla o columna esperada por JPA. |
| `spring.jpa.properties.hibernate.default_schema` | `brainforge` | Esquema por defecto para entidades JPA | Debe coincidir con el esquema de Flyway. |
| `spring.flyway.enabled` | `${SPRING_FLYWAY_ENABLED:true}` | Activa Flyway embebido en local; desactivado en Docker | En `docker-compose.yaml` se inyecta `SPRING_FLYWAY_ENABLED=false`. |
| `spring.flyway.default-schema` | `brainforge` | Esquema destino y ubicación del historial | — |
| `spring.flyway.create-schemas` | `true` | Crea el esquema si no existe | — |
| `spring.flyway.baseline-on-migrate` | `false` | Impide crear líneas base automáticas sobre esquemas preexistentes sin historial | Evita que `V1` se omita silenciosamente. |
| `spring.flyway.locations` | `classpath:db/migration` | Ubicación de los scripts | — |
| `spring.flyway.url` / `user` / `password` | `${DB_URL}` / `${DB_USER}` / `${DB_PASSWORD}` | Conexión dedicada para Flyway | — |
| `logging.level.org.flywaydb` | `DEBUG` | Nivel de log de Flyway | Permite inspeccionar en consola la detección y aplicación de scripts. |

### 4.2 Parámetros del contenedor Flyway CLI

| Parámetro | Valor | Propósito |
|-----------|-------|-----------|
| Imagen | `flyway/flyway:11.3.4` | Versión fijada para garantizar builds reproducibles |
| `-url` | `jdbc:postgresql://db:5432/brainforge_db` | Conexión por la red interna de Compose |
| `-defaultSchema` | `brainforge` | Esquema destino y ubicación de `flyway_schema_history` |
| `-createSchemas` | `true` | Crea `brainforge` si no existe |
| `-connectRetries` | `60` | Reintentos de conexión durante el arranque |
| Ubicación de scripts | `/flyway/sql` (montado desde el repo) | Ubicación por defecto del CLI |

### 4.3 Variables de entorno (`.env`)

| Variable | Uso | Valor esperado (`.env.example`) |
|----------|-----|---------------------------------|
| `DB_USER` / `DB_PASSWORD` | Credenciales de PostgreSQL, Flyway y backend | `postgres` / `postgres` (o definidas por cada desarrollador) |
| `DB_URL` | Conexión del backend y Flyway embebido al ejecutarse **fuera** de Docker (`bootRun`) | `jdbc:postgresql://localhost:5434/brainforge_db` |

> [!NOTE]
> Cuando el backend se ejecuta **dentro** de Docker Compose, no utiliza `DB_URL`: el contenedor recibe directamente `SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/brainforge_db` hacia la red interna `brainforge_network`.

---

## 5. Inventario de migraciones

| Versión | Archivo | Contenido |
|---------|---------|-----------|
| `1` | [`V1__esquema_inicial.sql`](../../src/main/resources/db/migration/V1__esquema_inicial.sql) | Extensión `vector` (en `public`) y 24 tablas: usuarios y autenticación (`users`, `otps`, `teacher_requests`), catálogo anatómico (`anatomical_systems`, `organs`, `anatomical_structures`), gestión académica (`courses`, `course_modules`, `course_students`, `activities`, `practices`, `evaluations`, `course_access_codes`, `module_access`, `practice_access`, `evaluation_allowed_students`, `evaluation_attempts`, `lesson_allowed_students`, `lesson_attempts`), progreso (`user_progress`) e IA (`ai_models`, `tutor_sessions`, `tutor_messages`, `tutor_knowledge` con `embedding vector(768)`). |
| `2` | [`V2__indices_funciones.sql`](../../src/main/resources/db/migration/V2__indices_funciones.sql) | Índices B-tree sobre todas las claves foráneas y filtros frecuentes, índice único parcial `uq_teacher_requests_user_pending` (`WHERE status = 'pending'`), índice vectorial **HNSW** (`vector_cosine_ops`) sobre `tutor_knowledge.embedding` y función genérica `set_updated_at()`. |
| `3` | [`V3__triggers_funciones.sql`](../../src/main/resources/db/migration/V3__triggers_funciones.sql) | Triggers `updated_at` para las 15 tablas mutables, funciones de control de acceso (`is_module_enabled`, `is_practice_enabled`, `set_module_access`, `set_practice_access`), vistas (`student_module_access`, `student_practice_access`), búsqueda semántica RAG (`search_tutor_knowledge` con `VECTOR(768)`), flujo de aprobación docente (`process_teacher_request`) y comentarios `COMMENT ON TABLE` para las 24 tablas del esquema. |

**Siguiente versión disponible:** `V4`.

---

## 6. Convenciones de nombrado y ubicación

### 6.1 Ubicación

```text
src/main/resources/db/migration/
```

No se admiten subdirectorios ni ubicaciones adicionales sin actualizar simultáneamente `docker-compose.yaml` y `application.yaml`.

### 6.2 Formato del nombre

```text
V<versión>__<descripción>.sql
│ │        │ │
│ │        │ └─ snake_case, minúsculas, verbo + objeto, en español
│ │        └─── DOS guiones bajos (separador obligatorio)
│ └──────────── entero incremental; "_" simple para subversiones (4_1 → 4.1)
└────────────── "V" mayúscula = migración versionada
```

| Ejemplo | Válido | Motivo |
|---------|:------:|--------|
| `V4__crear_tabla_notificaciones.sql` | SI | Formato correcto |
| `V5__agregar_columna_telefono_a_users.sql` | SI | Describe acción y objeto |
| `V5_1__crear_indice_users_telefono.sql` | SI | Subversión `5.1` |
| `v4__crear_tabla.sql` | NO | `v` minúscula: Flyway no lo reconoce |
| `V4_crear_tabla.sql` | NO | Un solo guion bajo: Flyway no lo reconoce |
| `V4__CrearTabla.sql` | +/- | Funciona, pero incumple la convención `snake_case` |
| `V3__corregir_users.sql` | NO | Versión `3` ya existe → error de versión duplicada |

> [!WARNING]
> Un archivo con nombre mal formado **no produce error**: Flyway simplemente lo ignora. Verifica siempre con `flyway info` (§10.2) que tu script aparece como `Pending` antes de abrir el PR.

### 6.3 Migraciones repetibles (opcional)

Para objetos que se redefinen completos con `CREATE OR REPLACE` (vistas, funciones), Flyway admite migraciones repetibles con prefijo `R__` (p. ej. `R__vistas_estudiante.sql`), que se reejecutan cuando cambia su *checksum*. Su adopción debe acordarse en equipo; hasta entonces, **todo** cambio se realiza con migraciones versionadas `V`.

---

## 7. Estándares de escritura de scripts SQL

### 7.1 Reglas obligatorias

1. **Un propósito por script.** Un cambio lógico (una funcionalidad o corrección) por archivo.
2. **No calificar con el esquema.** Escribir `CREATE TABLE notificaciones (...)`, no `brainforge.notificaciones`. Flyway fija el esquema por defecto; calificar a mano acopla los scripts al nombre del esquema.
3. **Nombrar todas las restricciones** siguiendo el patrón existente:

   | Tipo | Patrón | Ejemplo |
   |------|--------|---------|
   | Clave primaria compuesta | `pk_<tabla>` | `pk_course_students` |
   | Clave foránea | `fk_<tabla>_<referencia>` | `fk_lessons_module` |
   | Única | `uq_<tabla>_<columnas>` | `uq_users_email` |
   | Check | `ck_<tabla>_<regla>` | `ck_users_role` |
   | Índice | `idx_<tabla>_<columnas>` | `idx_lessons_module_id` |
   | Trigger | `trg_<tabla>_<propósito>` | `trg_users_updated_at` |

4. **Tipos estándar del proyecto:** `UUID` con `DEFAULT gen_random_uuid()` para PK, `TIMESTAMPTZ` para marcas de tiempo (`DATE` para fechas sin hora como `birth_date`), `JSONB` para estructuras flexibles, `TEXT`/`VARCHAR(n)` según corresponda.
5. **Columnas de auditoría:** toda tabla mutable incluye `created_at` y `updated_at` (`TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP`) y un trigger que invoque `set_updated_at()`.
6. **Indexar toda clave foránea** usada en filtros o *joins*.
7. **Documentar** tablas nuevas con `COMMENT ON TABLE`.
8. **Sin datos de prueba.** Solo datos maestros necesarios para el funcionamiento (catálogos, roles). Los datos de desarrollo no se versionan como migraciones.
9. **Sin secretos** (contraseñas, tokens, claves) en ningún script.

### 7.2 pgvector

- La extensión ya está habilitada en `V1` (`CREATE EXTENSION IF NOT EXISTS vector SCHEMA public;`). **No** vuelvas a crearla en nuevas migraciones.
- La dimensión del vector debe coincidir con el modelo de *embeddings* en uso. La columna actual y la función `search_tutor_knowledge` usan `vector(768)`.
- Para nuevos índices vectoriales usar HNSW con el operador acorde a la métrica (`vector_cosine_ops`, `vector_l2_ops`, `vector_ip_ops`).

### 7.3 Organización por dominios dentro del esquema `brainforge`

El esquema `brainforge` agrupa cuatro dominios funcionales (*usuarios y autenticación*, *catálogo anatómico*, *gestión académica* e *IA Tutor*). Al diseñar nuevas migraciones:

- Declara siempre las claves foráneas (`FOREIGN KEY`) necesarias para mantener la integridad referencial en PostgreSQL, definiendo explícitamente la política `ON DELETE` (`CASCADE`, `RESTRICT` o `SET NULL`) acorde a las reglas del negocio.
- En la capa de persistencia (`infrastructure/out/persistence`), cada adaptador debe operar únicamente sobre los repositorios de su propio caso de uso, respetando los puertos definidos en `application/port/out`.

### 7.4 Cambios destructivos (patrón *expand / contract*)

Renombrar o eliminar columnas/tablas en uso rompe versiones del backend que aún estén desplegadas. Aplicar en fases:

1. **Expand** — `V(n)`: agregar la nueva estructura (columna/tabla) sin eliminar la anterior; migrar datos.
2. **Migrate code** — desplegar backend que use la nueva estructura.
3. **Contract** — `V(n+k)`: eliminar la estructura antigua cuando ninguna versión desplegada la use.

---

## 8. Flujo de trabajo del desarrollador

```mermaid
flowchart TD
    A["Sincronizar rama con develop"] --> B["Identificar la siguiente versión libre (V4, V5...)"]
    B --> C["Crear V#__descripcion.sql"]
    C --> D["Escribir DDL/DML siguiendo §7"]
    D --> E["docker compose run --rm flyway"]
    E --> F{"¿Éxito?"}
    F -- No --> G["Corregir el MISMO script<br/>(aún no está en develop)<br/>y reiniciar BD local §10.4"]
    G --> E
    F -- Sí --> H["Actualizar entidades JPA / adaptadores"]
    H --> I["Verificar con flyway info y ./gradlew bootRun / test"]
    I --> J["Abrir PR con checklist §14"]
    J --> K{"¿Otro PR tomó la misma versión?"}
    K -- Sí --> L["Renumerar antes del merge"]
    L --> J
    K -- No --> M["Merge a develop → script INMUTABLE"]
```

**Paso a paso:**

1. **Sincronizar:** `git pull origin develop` y revisar la última versión en `src/main/resources/db/migration/`.
2. **Crear** el archivo con la siguiente versión libre (ver [§6](#6-convenciones-de-nombrado-y-ubicación)).
3. **Escribir** el script cumpliendo [§7](#7-estándares-de-escritura-de-scripts-sql).
4. **Aplicar** localmente (cualquiera de las dos vías):
   ```bash
   docker compose up -d db
   docker compose run --rm flyway
   ```
   *(O bien ejecutando directamente `./gradlew bootRun`, que aplicará la migración antes de validar JPA).*
5. **Verificar** el estado (ver [§10.2](#102-consultar-el-estado-de-las-migraciones)): la nueva versión debe aparecer como `Success`.
6. **Adaptar el código:** entidades JPA (`infrastructure/out/persistence/entity`), mapeadores y adaptadores. Con `ddl-auto: validate`, el arranque del backend confirmará que las entidades coinciden con el esquema.
7. **Abrir el PR.** Si otro PR fusionado antes ocupa la misma versión, **renumerar** el script propio antes del *merge* (está permitido mientras no esté en `develop`/`main`).

> [!TIP]
> Mientras el script **solo exista en tu rama local**, puedes editarlo libremente: reinicia tu base de datos local (§10.4) y vuelve a aplicarlo. La inmutabilidad empieza en el momento del *merge* a una rama compartida.

---

## 9. Regla de inmutabilidad

> [!CAUTION]
> **Nunca modifiques, renombres ni elimines un script que ya esté en `develop` o `main`.**

Flyway registra en `brainforge.flyway_schema_history` la versión, descripción y **checksum (CRC32)** de cada script aplicado. En cada ejecución valida que los archivos coincidan con lo registrado. Alterar un script ya aplicado provoca `Validate failed: Migration checksum mismatch` en **todas** las bases de datos donde se aplicó (locales del equipo, pruebas, producción) y bloquea el despliegue.

**Corrección correcta (*roll-forward*):**

| Situación | Incorrecto | Correcto |
|-----------|--------------|------------|
| `VARCHAR` demasiado corto en `V2` | Editar `V2` | `V4__ampliar_longitud_users_full_name.sql` con `ALTER TABLE ... ALTER COLUMN ... TYPE VARCHAR(300);` |
| Falta un índice | Agregarlo en `V2` | `V4__crear_indice_<tabla>_<columna>.sql` |
| Columna sobrante | Quitarla de `V1` | `V4__eliminar_columna_<columna>_de_<tabla>.sql` (aplicar §7.4 si está en uso) |

> [!IMPORTANT]
> **Punto de congelación.** Tras consolidar el esquema inicial y resolver las observaciones de diseño en `V1`, `V2` y `V3`, **`V1`, `V2` y `V3` quedan congelados**; todo cambio posterior debe realizarse desde `V4` en adelante. Si tu base de datos local fue creada con una versión previa de `V1`–`V3`, reiníciala una vez (§10.4) para alinearte con los checksums definitivos.

---

## 10. Procedimientos operativos

> Los comandos usan **Docker Compose v2** (`docker compose`). Si utilizas la versión antigua, sustituye por `docker-compose`. Reemplaza `<DB_USER>` y `<DB_PASSWORD>` por los valores de tu `.env`.

### 10.1 Aplicar migraciones pendientes

```bash
# Toda la infraestructura (db -> flyway -> backend)
docker compose up -d

# Solo base de datos + migraciones por CLI
docker compose up -d db
docker compose run --rm flyway

# O desde el host con Spring Boot (Flyway embebido activo)
docker compose up -d db
./gradlew bootRun

# Revisar el resultado de la última ejecución del contenedor flyway
docker compose logs flyway
```

Salida esperada: `Successfully applied N migrations to schema "brainforge"` o `Schema "brainforge" is up to date. No migration necessary.`

### 10.2 Consultar el estado de las migraciones

**Con Flyway CLI** (muestra también migraciones pendientes):

```bash
docker compose run --rm flyway \
  -url=jdbc:postgresql://db:5432/brainforge_db \
  -user=<DB_USER> -password=<DB_PASSWORD> \
  -defaultSchema=brainforge info
```

**Con SQL** (solo migraciones aplicadas):

```bash
docker exec -it brainforge_postgres_vector_service \
  psql -U <DB_USER> -d brainforge_db -c \
  "SELECT installed_rank, version, description, checksum, installed_on, success
     FROM brainforge.flyway_schema_history
    ORDER BY installed_rank;"
```

> En PowerShell, reemplaza el carácter de continuación `\` por `` ` `` o escribe el comando en una sola línea.

### 10.3 Validar sin aplicar cambios

```bash
docker compose run --rm flyway \
  -url=jdbc:postgresql://db:5432/brainforge_db \
  -user=<DB_USER> -password=<DB_PASSWORD> \
  -defaultSchema=brainforge validate
```

### 10.4 Reiniciar la base de datos local

> [!CAUTION]
> Solo para entornos **locales**. Estas operaciones eliminan datos de forma irreversible.

**Opción A — Eliminar solo el esquema (recomendada, conserva el contenedor y MinIO):**

```bash
docker exec -it brainforge_postgres_vector_service \
  psql -U <DB_USER> -d brainforge_db -c "DROP SCHEMA brainforge CASCADE;"
docker compose run --rm flyway
```

La extensión `vector` reside en `public` y no se ve afectada.

**Opción B — Eliminar solo el volumen de PostgreSQL:**

```bash
docker compose rm -sf backend flyway db
docker volume rm pgdata_brainforge_volume
docker compose up -d
```

**Opción C — Eliminar todos los volúmenes del proyecto:**

```bash
docker compose down -v
docker compose up -d
```

> [!WARNING]
> `docker compose down -v` también elimina `minio_data_volume` (archivos e imágenes de perfil almacenados en MinIO). Úsala solo si deseas reiniciar **toda** la infraestructura.

### 10.5 Reparar el historial (`repair`)

`repair` recalcula los checksums registrados para que coincidan con los archivos actuales y elimina registros de migraciones fallidas. **No modifica el esquema.**

```bash
docker compose run --rm flyway \
  -url=jdbc:postgresql://db:5432/brainforge_db \
  -user=<DB_USER> -password=<DB_PASSWORD> \
  -defaultSchema=brainforge repair
```

> [!WARNING]
> Usa `repair` únicamente cuando hayas verificado que el **estado real** de la base de datos coincide con el contenido actual de los scripts (p. ej., un cambio de solo comentarios o espacios). Si el script cambió su DDL, `repair` ocultará la divergencia y el esquema quedará inconsistente con el código.

---

## 11. Despliegue en entornos compartidos

Procedimiento recomendado para entornos de pruebas o producción:

| # | Paso | Comando / Acción |
|---|------|------------------|
| 1 | Respaldo previo | `pg_dump -Fc -n brainforge -d brainforge_db -f brainforge_<fecha>.dump` |
| 2 | Revisar pendientes | `flyway info` — confirmar que solo aparecen las versiones esperadas |
| 3 | Validar | `flyway validate` — debe finalizar sin errores |
| 4 | Migrar | `flyway migrate` (contenedor `flyway`) **antes** de iniciar la nueva versión del backend |
| 5 | Verificar | `flyway info` → todas las versiones en `Success`; revisar logs |
| 6 | Desplegar backend | Iniciar la nueva versión de la aplicación (`ddl-auto: validate` verificará la coherencia al arrancar) |
| 7 | *Smoke test* | `GET /actuator/health` y validación funcional básica |

> [!NOTE]
> En `docker-compose.yaml`, `backend` declara `depends_on.flyway.condition: service_completed_successfully`, por lo que Compose garantiza automáticamente que el contenedor `flyway` termine con código `0` antes de iniciar `backend`. En despliegues fuera de Docker Compose (Kubernetes, CI/CD dedicados), ejecuta la migración como *init container* o *job* previo al despliegue.

**Consideraciones:**

- PostgreSQL ejecuta el DDL dentro de transacciones: si un script falla, sus cambios se revierten completos. Excepción: sentencias no transaccionales como `CREATE INDEX CONCURRENTLY`, que deben ir en un script propio.
- Operaciones costosas sobre tablas grandes (reescrituras de columnas, índices) deben planificarse en ventanas de bajo tráfico.

---

## 12. Estrategia de reversión (rollback)

Flyway Community no ofrece `undo`. La política del proyecto es:

| Escenario | Estrategia |
|-----------|-----------|
| La migración falló durante su ejecución | PostgreSQL revierte la transacción automáticamente. Corregir el script (si no está en una rama compartida) o crear uno nuevo y reintentar. |
| La migración se aplicó, pero introduce un defecto | **Roll-forward:** nueva migración compensatoria (`V(n+1)__revertir_...sql`). |
| Pérdida o corrupción de datos | Restaurar desde el respaldo del paso 1 de §11 (`pg_restore`) y desplegar la versión previa del backend. |

---

## 13. Resolución de problemas

| # | Síntoma / Error | Causa raíz | Solución |
|---|-----------------|------------|----------|
| T-01 | `Validate failed: Migration checksum mismatch for migration version X` | Se modificó un script ya aplicado (en tu entorno o en el repositorio). | **Local:** reiniciar BD (§10.4 Opción A). **Compartido:** restaurar el script original desde Git y crear una nueva migración con el cambio. `repair` solo si el cambio no afecta el DDL (§10.5). |
| T-02 | El script nuevo no se aplica y no hay error | Nombre mal formado (`v` minúscula, un solo `_`, extensión distinta de `.sql`). | Corregir el nombre según §6.2 y verificar con `flyway info`. |
| T-03 | `./gradlew bootRun` falla con `Schema-validation: missing table [...]` y no hay logs de Flyway | `SPRING_FLYWAY_ENABLED=false` está definido en las variables de entorno locales o en `.env`. | Eliminar `SPRING_FLYWAY_ENABLED=false` del entorno local (o establecer `true`) o aplicar las migraciones con `docker compose run --rm flyway`. |
| T-04 | `Found more than one migration with version X` | Dos scripts con la misma versión (normalmente tras un *merge*). | Renumerar el script que aún no esté aplicado en entornos compartidos. |
| T-05 | `Detected resolved migration not applied to database: X` | Se fusionó una versión menor que otra ya aplicada (ramas paralelas). | Renumerar el script a una versión superior a la última aplicada. |
| T-06 | `Found non-empty schema(s) "brainforge" but no schema history table` | El esquema contiene objetos creados fuera de Flyway y `baseline-on-migrate` está en `false`. | **Local:** reiniciar BD (§10.4). **Compartido:** evaluar `flyway baseline` con el equipo antes de migrar. |
| T-07 | `ERROR: type "vector" does not exist` | Extensión no instalada o `public` fuera del `search_path` de la sesión. | Verificar `SELECT extname, extnamespace::regnamespace FROM pg_extension;` y que la imagen sea `pgvector/pgvector`. |
| T-08 | `Connection refused` / `UnknownHostException: db` | URL incorrecta para el contexto de ejecución. | Desde el host (`.env` → `DB_URL`): `localhost:5434`. Dentro de Compose (`SPRING_DATASOURCE_URL`): `db:5432`. |
| T-09 | `Schema-validation: missing column / wrong column type` al iniciar el backend | Desfase entre una entidad JPA (`@Entity`) y la definición SQL de la tabla en las migraciones. | Alinear la anotación JPA con el tipo/nombre de la columna en PostgreSQL o crear una nueva migración `V(n)` si falta el cambio en base de datos. |
| T-10 | Error SQL en una migración nueva | Sintaxis o dependencia de objetos inexistente. | Revisar `docker compose logs flyway` (o el log de arranque en `bootRun`). La transacción se revierte; corregir y reintentar. |

---

## 14. Checklist de revisión de PR

Copiar en la descripción de todo PR que incluya migraciones:

```markdown
### Migraciones de base de datos
- [ ] El nombre cumple `V<n>__<descripcion_snake_case>.sql` y la versión es la siguiente libre.
- [ ] No se modificó, renombró ni eliminó ningún script existente en develop/main.
- [ ] Los objetos no están calificados con el esquema (`brainforge.`).
- [ ] Restricciones e índices nombrados según la convención (§7.1).
- [ ] Toda FK nueva tiene índice.
- [ ] Tablas mutables incluyen `created_at`, `updated_at` y trigger `set_updated_at()`.
- [ ] Tablas nuevas documentadas con `COMMENT ON TABLE`.
- [ ] Cambios destructivos siguen el patrón expand/contract (§7.4).
- [ ] No contiene datos de prueba ni secretos.
- [ ] Se aplicó localmente (`docker compose run --rm flyway` o `./gradlew bootRun`) sin errores.
- [ ] Entidades JPA y adaptadores actualizados y validados con `ddl-auto: validate`.
```

---

## 15. Historial de cambios del documento

| Fecha | Versión | Descripción |
|-------|---------|-------------|
| 2026-09-28 | 0.1 | Borrador inicial (en construcción). |
| 2026-10-19 | 1.0 | Reescritura completa: alineación con la arquitectura real (monolito, esquema único), documentación de los mecanismos de ejecución, referencia de configuración, inventario de migraciones, estándares SQL, procedimientos operativos, despliegue, rollback, catálogo de errores y deuda técnica. |
| 2026-10-19 | 1.1 | Actualización tras resolver la deuda técnica de configuración y esquema (`P-01`–`P-08` y `S-01`–`S-07`), alineación de entidades JPA con `ddl-auto: validate` y sincronización con el [ADR-0003](../adr/0003-implement-flyway-migration.md) redefinido para el esquema unificado `brainforge`. |
