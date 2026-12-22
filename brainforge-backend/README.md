# BrainForge Backend

Plataforma e-learning implementada bajo los principios de Arquitectura Hexagonal.

## Stack Tecnológico
* **Framework:** Spring Boot (Java)
* **Persistencia:** PostgreSQL (con pgvector)
* **Migraciones:** Flyway
* **Almacenamiento de Objetos:** MinIO
* **Seguridad:** Autenticación JWT y códigos OTP (Google SMTP).
* **Observabilidad:** Spring Boot Actuator, Prometheus y Grafana.

## Requisitos Previos
* Java JDK 25 LTS
* Docker y Docker Compose (para levantar la base de datos y MinIO)
* Gradle

## Inicio Rápido
1. Levanta los servicios de infraestructura mediante Docker Compose. Puedes ver los detalles en la [Guía de Setup Local](docs/runbooks/local-setup.md).
2. Verifica la configuración de las bases de datos consultando el [Runbook de Migraciones](docs/runbooks/database-migration.md).
3. Compila y ejecuta la aplicación:
   ```bash
   ./gradlew bootRun