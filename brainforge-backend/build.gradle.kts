plugins {
    id("java")
    id("org.springframework.boot") version "4.0.6"
    id("io.spring.dependency-management") version "1.1.7"
    id("io.freefair.lombok") version "9.5.0"
}

group = "com.uce"
version = "1.0-SNAPSHOT"
description = "brainforge-backend"


java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:1.0.0")
    }
}

repositories {
    mavenCentral()
    maven { url = uri("https://repo.spring.io/milestone") }
}


dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")

    // Web
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")


    //OpenAPI (Swagger)
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.1.1")

    //Pruebas
    testImplementation("org.springframework.boot:spring-boot-starter-restclient-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webflux-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Base de Datos
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.postgresql:postgresql:42.7.8")

    // Utilidades, Validación y Vistas (Eliminado el duplicado de validation)
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")

    // Corrección del error de Hibernate (Se eliminó la versión manual, Spring la gestionará)
    implementation("com.fasterxml:classmate")

    // JWT
    implementation("io.jsonwebtoken:jjwt-api:0.11.5")
    implementation("io.jsonwebtoken:jjwt-impl:0.11.5")
    implementation("io.jsonwebtoken:jjwt-jackson:0.11.5")
    // Seguridad
    implementation("org.springframework.boot:spring-boot-starter-security")

    // Cacheable
    implementation ("org.springframework.boot:spring-boot-starter-cache")
    // Dependencia principal de reintentos
    implementation("org.springframework.retry:spring-retry:2.0.5")
    // Requisito de Spring Boot para que los reintentos funcionen por debajo
    implementation("org.springframework.boot:spring-boot-starter-aop:3.2.0")

// Necesario en Caso de hacer un Chat LLM
    // pgvector
    implementation("com.pgvector:pgvector:0.1.4")

    // Flyway
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    // PDF y Excel
    implementation("org.apache.pdfbox:pdfbox:3.0.0")
    implementation("org.apache.poi:poi-ooxml:5.4.0")

    // Google API Client
    implementation("com.google.api-client:google-api-client:2.2.0")

    //S3 Storage (RustFS)
    implementation("software.amazon.awssdk:s3:2.25.11")

    //Mail
    implementation("org.springframework.boot:spring-boot-starter-mail")

    // Monitoreo y Métricas
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("io.micrometer:micrometer-registry-prometheus")

    //Clean Architecture Review
    testImplementation("com.tngtech.archunit:archunit-junit5:1.4.1")
}

tasks.test {
    useJUnitPlatform()
}