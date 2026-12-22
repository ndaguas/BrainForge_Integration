# Runbook: Configuración y Despliegue del Entorno Local

| Campo                     | Valor                                                                                                                        |
|---------------------------|------------------------------------------------------------------------------------------------------------------------------|
| **Sistema**               | BrainForge Backend (`BrainForge_BackEnd`)                                                                                    |
| **Componente**            | Spring Boot 4.0.6 · Java 25 · PostgreSQL 16 (`pgvector`) · Flyway · MinIO · Prometheus · Grafana                             |
| **Tipo de documento**     | Runbook operativo y guía de *onboarding*                                                                                     |
| **Audiencia**             | Desarrolladores backend, QA, DevOps                                                                                          |
| **Estado**                | Vigente                                                                                                                      |
| **Última revisión**       | 2026-10-19                                                                                                                   |
| **Documentos relacionados** | [ADR-0001 Clean Architecture](../adr/0001-find-better-architecture.md) · [ADR-0002 PostgreSQL + pgvector](../adr/0002-use-postgres-pgvector.md) · [ADR-0003 Flyway](../adr/0003-implement-flyway-migration.md) · [Migraciones de BD](./database-migration.md) |

---

## Tabla de contenidos

1. [Propósito y alcance](#1-propósito-y-alcance)
2. [Arquitectura del entorno local](#2-arquitectura-del-entorno-local)
3. [Prerrequisitos de software y hardware](#3-prerrequisitos-de-software-y-hardware)
4. [Configuración de variables de entorno (`.env`)](#4-configuración-de-variables-de-entorno-env)
5. [Modos de ejecución](#5-modos-de-ejecución)
6. [Catálogo de servicios, puertos y credenciales iniciales](#6-catálogo-de-servicios-puertos-y-credenciales-iniciales)
7. [Verificación del entorno (*Smoke Tests*)](#7-verificación-del-entorno-smoke-tests)
8. [Operaciones habituales y mantenimiento](#8-operaciones-habituales-y-mantenimiento)
9. [Resolución de problemas frecuentes](#9-resolución-de-problemas-frecuentes)
10. [Historial de cambios del documento](#10-historial-de-cambios-del-documento)

---

## 1. Propósito y alcance

Este documento establece el procedimiento estándar para configurar, levantar, verificar y depurar el entorno de desarrollo local de **BrainForge Backend**.

**Incluye:**

- Requisitos de herramientas y versiones exactas exigidas por la compilación (`build.gradle.kts` y `Dockerfile`).
- Configuración detallada del archivo `.env` según el modo de trabajo elegido.
- Instrucciones paso a paso para los dos flujos de ejecución soportados:
  - **Modo A (Híbrido / Desarrollo en IDE):** Infraestructura en Docker + Backend ejecutado localmente con `./gradlew bootRun` o desde IntelliJ IDEA.
  - **Modo B (Full Docker Compose):** Todos los servicios (incluido el contenedor `backend`) ejecutándose dentro de Docker.
- Mapa de puertos, accesos a consolas de administración, usuario administrador semilla y guía de diagnóstico.

---

## 2. Arquitectura del entorno local

El entorno local está orquestado mediante [`docker-compose.yaml`](../../docker-compose.yaml) sobre la red puente `brainforge_network`:

```mermaid
flowchart TB
    subgraph Host["Máquina Host (Desarrollador)"]
        IDE["IntelliJ IDEA / ./gradlew bootRun<br/>(Puerto 8080 - Modo A)"]
    end

    subgraph Compose["Docker Compose · brainforge_network"]
        BE["backend (Spring Boot)<br/>Host: 8082 → Contenedor: 8080<br/>(Modo B)"]
        FW["flyway (CLI 11.3.4)<br/>Aplica V1..Vn al iniciar"]
        DB[("db (pgvector:pg16)<br/>Host: 5434 → Contenedor: 5432<br/>Volumen: pgdata_brainforge_volume")]
        MINIO[("minio (S3 Storage)<br/>API: 9000 · Consola: 9001<br/>Volumen: minio_data_volume")]
        PROM["prometheus<br/>Host: 9091 → Contenedor: 9090"]
        GRAF["grafana<br/>Host: 3001 → Contenedor: 3000"]
    end

    IDE -. "JDBC localhost:5434 / HTTP localhost:9000" .-> DB & MINIO
    FW -- "1. migrate (db:5432)" --> DB
    FW -. "2. service_completed_successfully" .-> BE
    BE -- "JDBC db:5432" --> DB
    BE -- "HTTP minio:9000" --> MINIO
    PROM -- "scrape /actuator/prometheus" --> BE
    GRAF -- "datasource" --> PROM
```

---

## 3. Prerrequisitos de software y hardware

Verifica las versiones instaladas antes de clonar y levantar el proyecto:

| Herramienta | Versión requerida | Comando de verificación | Notas |
|-------------|-------------------|-------------------------|-------|
| **Java Development Kit (JDK)** | **JDK 25** (Eclipse Temurin recomendado) | `java -version` | Exigido por el *toolchain* de [`build.gradle.kts`](../../build.gradle.kts) (`JavaLanguageVersion.of(25)`). Necesario para el **Modo A**. |
| **Docker Engine** | `>= 24.0` | `docker --version` | En Windows/macOS se recomienda Docker Desktop con motor WSL 2 activado. |
| **Docker Compose** | `v2.x` | `docker compose version` | Integrado como plugin `docker compose` (sin guion). |
| **Git** | `>= 2.40` | `git --version` | Configurar `core.autocrlf=input` o `false` para evitar problemas en scripts dentro de contenedores Alpine. |
| **IDE** | IntelliJ IDEA 2025.x+ (Community o Ultimate) | — | Con soporte para Java 25 y plugin de Lombok habilitado. |

> [!NOTE]
> No necesitas instalar Gradle ni PostgreSQL de forma local: el proyecto incluye el **Gradle Wrapper** (`./gradlew` / `gradlew.bat`) y PostgreSQL 16 con `pgvector` se ejecuta íntegramente en contenedor.

---

## 4. Configuración de variables de entorno (`.env`)

El backend y Docker Compose leen las variables desde un archivo `.env` ubicado en la raíz del repositorio (ignorado por Git).

### 4.1 Crear el archivo `.env`

**En Linux / macOS / Git Bash:**
```bash
cp .env.example .env
```

**En Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
```

### 4.2 Referencia de variables

Revisa y ajusta los valores de tu archivo `.env` tomando como base [`.env.example`](../../.env.example):

| Categoría | Variable | Valor en `.env.example` | Descripción |
|-----------|----------|-------------------------|-------------|
| **Seguridad y Terceros** | `MAIL_USERNAME` | `tucorreo@gmail.com` | Cuenta SMTP para envío de códigos OTP (correo de verificación y recuperación). |
| | `MAIL_PASSWORD` | `xxxxxxxxxxxxxx` | Contraseña de aplicación (*App Password*) de 16 caracteres de Gmail. |
| | `GOOGLE_CLIENT_ID` | `tu_client_id...` | Client ID de OAuth 2.0 configurado en Google Cloud Console. |
| | `INITIAL_ADMIN_PASSWORD` | `admin` | Contraseña para el usuario administrador semilla (`admin@brainforge.com`) creado en el primer arranque. |
| | `JWT_SECRET` *(opcional)* | *(valor Base64 por defecto)* | Clave secreta en Base64 para firma de tokens JWT (`>= 256 bits`). |
| **Base de Datos** | `DB_URL` | `jdbc:postgresql://localhost:5434/brainforge_db` | URL JDBC usada cuando el backend corre en el **host** (Modo A). |
| | `DB_USER` | `postgres` | Usuario de PostgreSQL. |
| | `DB_PASSWORD` | `postgres` | Contraseña de PostgreSQL. |
| **Almacenamiento (MinIO)** | `MINIO_URL` | `http://minio:9000` *(Modo B)* o `http://localhost:9000` *(Modo A)* | URL interna de conexión del backend hacia MinIO (ver advertencia abajo). |
| | `MINIO_PUBLIC_URL` | `http://localhost:9000` *(o `http://10.0.2.2:9000` para emulador Android)* | URL base con la que se construyen los enlaces públicos de imágenes y archivos. |
| | `MINIO_ACCESS_KEY` | `admin` | Usuario administrador de MinIO (`MINIO_ROOT_USER`). |
| | `MINIO_SECRET_KEY` | `password` | Contraseña de MinIO (`MINIO_ROOT_PASSWORD`, mínimo 8 caracteres). |
| **URL Pública** | `BACKEND_PUBLIC_URL` | `http://10.0.2.2:8080` | URL externa de referencia para clientes móviles / frontend. |

> [!IMPORTANT]
> **Ajuste de `MINIO_URL` según el modo de ejecución:**
> - Si ejecutas el backend **desde IntelliJ IDEA / `./gradlew bootRun` (Modo A)**, define en tu `.env`:
>   ```properties
>   MINIO_URL=http://localhost:9000
>   ```
> - Si ejecutas el backend **dentro del contenedor de Docker Compose (Modo B)**, define en tu `.env`:
>   ```properties
>   MINIO_URL=http://minio:9000
>   ```

---

## 5. Modos de ejecución

Elige **uno** de los dos modos según tu tarea actual.

### 5.1 Modo A — Desarrollo desde el IDE / Host (Recomendado para programar y depurar)

En este flujo, Docker ejecuta únicamente la infraestructura (`db` y `minio`), mientras que el backend de Spring Boot se ejecuta directamente en tu máquina para aprovechar la recarga rápida y el depurador (*debugger*) de IntelliJ IDEA.

**1. Levantar la infraestructura base y aplicar migraciones:**
```bash
docker compose up -d db minio
```

**2. Confirmar en `.env` que `MINIO_URL` apunta a `localhost`:**
```properties
DB_URL=jdbc:postgresql://localhost:5434/brainforge_db
MINIO_URL=http://localhost:9000
```

**3. Ejecutar el backend:**

- **Por terminal (Linux/macOS):**
  ```bash
  ./gradlew bootRun
  ```
- **Por terminal (Windows PowerShell):**
  ```powershell
  .\gradlew.bat bootRun
  ```
- **Desde IntelliJ IDEA:**
  Ejecutar la clase principal [`com.uce.brainForge.backEnd.Main`](../../src/main/java/com/uce/brainForge/backEnd/Main.java). Gracias a `spring.config.import: optional:file:./.env[.properties]` en [`application.yaml`](../../src/main/resources/application.yaml), Spring Boot carga automáticamente el archivo `.env` de la raíz.

> [!NOTE]
> En el Modo A, **Flyway embebido** está activo por defecto (`SPRING_FLYWAY_ENABLED=true`), por lo que al iniciar `bootRun` aplicará automáticamente cualquier migración pendiente en `src/main/resources/db/migration/` y a continuación Hibernate validará las entidades (`ddl-auto: validate`).

El backend quedará disponible en **`http://localhost:8080`**.

---

### 5.2 Modo B — Entorno completo en Docker Compose (Pruebas de integración y observabilidad)

En este flujo se construyen y levantan todos los contenedores definidos en [`docker-compose.yaml`](../../docker-compose.yaml): PostgreSQL, Flyway CLI, MinIO, Backend, Prometheus y Grafana.

**1. Confirmar en `.env` que `MINIO_URL` apunta al nombre del servicio en la red de Docker:**
```properties
MINIO_URL=http://minio:9000
```

**2. Construir y levantar todos los servicios en segundo plano:**
```bash
docker compose up -d --build
```

Secuencia automática de arranque:
1. `db` inicia y supera su *healthcheck* (`pg_isready`).
2. `flyway` se conecta a `db:5432`, aplica las migraciones `V1`–`Vn` sobre el esquema `brainforge` y finaliza con código `0`.
3. `backend` espera a que `db` esté sano y a que `flyway` haya terminado con éxito (`service_completed_successfully`), e inicia con `SPRING_FLYWAY_ENABLED=false` y `SPRING_JPA_HIBERNATE_DDL_AUTO=validate`.
4. `prometheus` y `grafana` inician para recolectar métricas desde `backend:8080/actuator/prometheus`.

El backend contenedorizado quedará expuesto en el host en **`http://localhost:8082`**.

> [!WARNING]
> **Evita ejecutar ambos modos al mismo tiempo contra el mismo puerto o confundir los endpoints:** recuerda que `bootRun` (Modo A) escucha en el puerto **`8080`**, mientras que el contenedor `backend` (Modo B) publica el puerto **`8082`** (`8082:8080`). Si vas a trabajar en Modo A, puedes detener el contenedor del backend con `docker compose stop backend`.

---

## 6. Catálogo de servicios, puertos y credenciales iniciales

### 6.1 Puertos y URLs en el Host

| Servicio | Nombre del contenedor | Puerto Host → Contenedor | URL de acceso local |
|----------|-----------------------|--------------------------|---------------------|
| **Backend (Modo A - `bootRun`)** | *(Proceso en el host)* | `8080` | `http://localhost:8080` |
| **Backend (Modo B - Docker)** | `brainforge_backend_service` | `8082 -> 8080` | `http://localhost:8082` |
| **Swagger UI (OpenAPI)** | — | `8080` o `8082` | `http://localhost:<puerto>/swagger-ui.html` |
| **Especificación OpenAPI JSON** | — | `8080` o `8082` | `http://localhost:<puerto>/api-docs` |
| **Healthcheck & Métricas (Actuator)** | — | `8080` o `8082` | `http://localhost:<puerto>/actuator/health` |
| **PostgreSQL 16 + `pgvector`** | `brainforge_postgres_vector_service` | `5434 -> 5432` | `jdbc:postgresql://localhost:5434/brainforge_db` |
| **Flyway CLI** | `brainforge_flyway_service` | *(Red interna)* | *(Ejecución efímera tipo Job)* |
| **MinIO (API S3)** | `minio_service` | `9000 -> 9000` | `http://localhost:9000` |
| **MinIO (Consola Web)** | `minio_service` | `9001 -> 9001` | `http://localhost:9001` |
| **Prometheus** | `prometheus_service` | `9091 -> 9090` | `http://localhost:9091` |
| **Grafana** | `grafana_service` | `3001 -> 3000` | `http://localhost:3001` |

### 6.2 Credenciales por defecto en desarrollo

| Componente | Usuario / Email | Contraseña | Origen de configuración |
|------------|-----------------|------------|-------------------------|
| **Usuario Admin de BrainForge** | `admin@brainforge.com` | Valor de `INITIAL_ADMIN_PASSWORD` en `.env` (por defecto `admin` en `.env.example`) | Creado automáticamente al arrancar por [`AdminInitializerConfig`](../../src/main/java/com/uce/brainForge/backEnd/infrastructure/config/AdminInitializerConfig.java) si no existe ningún usuario con rol `ADMIN`. |
| **PostgreSQL (`brainforge_db`)** | Valor de `DB_USER` (`postgres`) | Valor de `DB_PASSWORD` (`postgres`) | `.env` |
| **MinIO Consola Web** | Valor de `MINIO_ACCESS_KEY` (`admin`) | Valor de `MINIO_SECRET_KEY` (`password`) | `.env` (los buckets `perfiles` y `archivos` se crean automáticamente con política pública de lectura al subir el primer archivo). |
| **Grafana** | `admin` | `admin` | `docker-compose.yaml` (`GF_SECURITY_ADMIN_PASSWORD`) |

---

## 7. Verificación del entorno (*Smoke Tests*)

Una vez iniciado el entorno, ejecuta las siguientes comprobaciones para asegurarte de que todos los componentes están operativos:

### 7.1 Estado de los contenedores
```bash
docker compose ps -a
```
- `brainforge_postgres_vector_service` debe mostrar estado **`Up (healthy)`**.
- `brainforge_flyway_service` debe mostrar estado **`Exited (0)`**.
- `minio_service` debe mostrar estado **`Up`**.

### 7.2 Healthcheck del Backend
Sustituye `<PUERTO>` por `8080` (Modo A) u `8082` (Modo B):
```bash
curl http://localhost:<PUERTO>/actuator/health
```
Respuesta esperada: `"status":"UP"` incluyendo el estado de la base de datos (`db`) y del espacio en disco (`diskSpace`).

### 7.3 Interfaz interactiva de la API (Swagger UI)
Abre en el navegador:
- Modo A: `http://localhost:8080/swagger-ui.html`
- Modo B: `http://localhost:8082/swagger-ui.html`

Prueba el endpoint de inicio de sesión (`POST /api/v1/auth/login` o equivalente en el controlador de usuarios) con el usuario semilla `admin@brainforge.com`.

---

## 8. Operaciones habituales y mantenimiento

### 8.1 Consultar logs en tiempo real
```bash
# Logs de todos los servicios
docker compose logs -f

# Logs de un servicio específico
docker compose logs -f backend
docker compose logs flyway
```

### 8.2 Recompilar la imagen del backend tras cambios en el código (Modo B)
```bash
docker compose up -d --build backend
```

### 8.3 Ejecutar las pruebas unitarias y de integración
```bash
./gradlew test
```

### 8.4 Detener el entorno
```bash
# Detener contenedores conservando los datos de PostgreSQL y MinIO
docker compose stop

# Eliminar contenedores y red conservando los volúmenes de datos
docker compose down

# Reinicio total (⚠️ ELIMINA todos los datos de PostgreSQL y MinIO)
docker compose down -v
```

> Para procedimientos específicos sobre migraciones de base de datos (inspección de historial, validación de checksums o reinicio exclusivo del esquema `brainforge`), consulta el [Runbook de Migraciones de Base de Datos con Flyway](./database-migration.md).

---

## 9. Resolución de problemas frecuentes

| # | Síntoma / Error | Causa raíz | Solución |
|---|-----------------|------------|----------|
| **L-01** | Error al compilar con Gradle: `Cannot find a Java installation matching: {languageVersion=25}` | El sistema o IntelliJ IDEA está utilizando una versión de JDK anterior (p. ej. JDK 17 o 21). | Instalar **JDK 25** y configurarlo en `JAVA_HOME` y en IntelliJ IDEA (*File → Project Structure → Project SDK* y *Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM*). |
| **L-02** | Error en Windows al construir el contenedor `backend`: `/bin/sh: ./gradlew: not found` | El archivo `gradlew` fue descargado por Git con saltos de línea Windows (`CRLF`) en lugar de Unix (`LF`). | Convertir `gradlew` a `LF` desde IntelliJ IDEA (esquina inferior derecha `CRLF -> LF`), ejecutar `git config core.autocrlf input` y reconstruir con `docker compose build --no-cache backend`. |
| **L-03** | `UnknownHostException: minio` al subir una foto de perfil ejecutando desde el IDE (Modo A) | `MINIO_URL` en `.env` está configurado como `http://minio:9000`, que solo se resuelve dentro de la red interna de Docker. | Cambiar a `MINIO_URL=http://localhost:9000` en `.env` cuando ejecutes el backend fuera de Docker (§4.2). |
| **L-04** | `Connection refused` hacia `localhost:9000` desde el contenedor `backend` (Modo B) | `MINIO_URL` en `.env` quedó en `http://localhost:9000`, por lo que el contenedor intenta conectarse a sí mismo. | Cambiar a `MINIO_URL=http://minio:9000` en `.env` y recrear el contenedor con `docker compose up -d backend`. |
| **L-05** | `Port 5434 / 8082 / 9000 is already allocated` | Otra instancia de PostgreSQL, MinIO o un contenedor previo está ocupando el puerto en el host. | Identificar el proceso con `netstat -ano \| findstr :<puerto>` (Windows) o `lsof -i :<puerto>` (Linux/macOS) y detener el proceso o contenedor en conflicto. |
| **L-06** | `Validate failed: Migration checksum mismatch` o `Schema-validation: wrong column type` | La base de datos local conserva un esquema creado con una versión antigua de las migraciones. | Reiniciar el esquema local según el procedimiento §10.4 de [database-migration.md](./database-migration.md): `docker exec -it brainforge_postgres_vector_service psql -U postgres -d brainforge_db -c "DROP SCHEMA brainforge CASCADE;"` seguido de `docker compose run --rm flyway`. |
| **L-07** | Fallo al enviar correos de OTP (`AuthenticationFailedException`) | `MAIL_USERNAME` o `MAIL_PASSWORD` contienen valores de plantilla o se usó la contraseña normal de Google en lugar de una *App Password*. | Generar una **Contraseña de Aplicación** en la cuenta de Google (requiere verificación en 2 pasos activa) y colocarla sin espacios en `MAIL_PASSWORD` dentro de `.env`. |

---

## 10. Historial de cambios del documento

| Fecha | Versión | Descripción |
|-------|---------|-------------|
| 2026-09-28 | 0.1 | Borrador inicial en construcción. |
| 2026-10-19 | 1.0 | Documentación técnica completa del entorno local: topología de contenedores, prerrequisitos reales (JDK 25, Docker Compose v2), referencia detallada de `.env`, separación de flujos de ejecución (Modo A en IDE vs Modo B en Docker), catálogo de puertos y credenciales iniciales, *smoke tests*, mantenimiento y resolución de problemas. |
