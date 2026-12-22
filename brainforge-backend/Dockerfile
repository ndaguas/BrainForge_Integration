# ==========================================
# Etapa 1: Construcción (Builder)
# ==========================================
FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /app

# Instalar certificados actualizados para evitar errores TLS con Maven Central
RUN apk add --no-cache ca-certificates

# Copiar el wrapper y los archivos de configuración de Gradle
COPY gradlew .
COPY gradle gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .

# Dar permisos de ejecución al wrapper
RUN chmod +x ./gradlew

# Descargar dependencias
RUN ./gradlew dependencies --no-daemon

# Copiar el código fuente y compilar
COPY src src
RUN ./gradlew bootJar --no-daemon

# ==========================================
# Etapa 2: Producción (Runtime)
# ==========================================
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Crear un usuario no root por seguridad (buenas prácticas)
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copiar el JAR generado desde la etapa builder
COPY --from=builder /app/build/libs/*.jar app.jar

# Exponer el puerto del microservicio
EXPOSE 8080

# Punto de entrada
ENTRYPOINT ["java", "-jar", "app.jar"]