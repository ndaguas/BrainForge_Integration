# 1. Encontrar la mejor arquitectura que garantice la seguridad y escalabilidad del sistema BrainForge en Spring Boot.

**Fecha:** 2026-09-01
**Estado:** Aceptado

## Contexto
Necesitamos escoger la mejor arquitectura para el backend que garantice escalabilidad, seguridad y facilidad de mantenimiento. La autenticación es un componente crítico, y queremos evitar almacenar credenciales sensibles en nuestra base de datos.

Opciones evaluadas:
1. Clean Architecture con autenticación propia (Spring Security + JWT).
```
📁 src/main/java/com/proyecto
├── 📁 domain            // EL NÚCLEO: Ignora Spring, JPA y la web.
│   ├── 📁 model
│   └── 📁 exception
│
├── 📁 application       // LA ORQUESTACIÓN: Define contratos (puertos).
│   ├── 📁 port
│   │   ├── 📁 in
│   │   └── 📁 out       // Ej. RagKnowledgePort, UserRepositoryPort
│   ├── 📁 usecase
│   └── 📁 command
│
└── 📁 infrastructure    // LOS DETALLES TÉCNICOS: Implementa los contratos.
    ├── 📁 in
    │   └── 📁 web       // Controladores REST y DTOs
    ├── 📁 out
    │   ├── 📁 persistence // Entidades JPA, Repositorios Spring Data, Adapters
    │   ├── 📁 ai          // Clientes LLM/Vector DB para el RAG
    │   └── 📁 document    // S3, MinIO
    ├── 📁 security      // Configuración JWT
    └── 📁 config        // Inyección de dependencias
```
2. MVC Architecture.
```
📁 src/main/java/com/proyecto
├── 📁 controllers       // Todos los endpoints de la aplicación.
│   ├── AdminController
│   └── RagQueryController
│
├── 📁 models            // Mezcla de modelos de base de datos y respuestas.
│   ├── 📁 entity        // Entidades JPA (@Entity)
│   └── 📁 dto           // Payloads HTTP
│
├── 📁 services          // Toda la lógica de negocio y llamadas externas mezcladas.
│   ├── AdminService
│   ├── RagService       // Conecta con LLMs directamente
│   └── DocumentService
│
├── 📁 repositories      // Todas las interfaces de JPA.
│   ├── UserRepository
│   └── DocumentRepository
│
├── 📁 security          // Filtros y configuraciones de Spring Security
├── 📁 exceptions        // Manejadores de errores globales (@ControllerAdvice)
└── 📁 config            // Beans de Spring Boot
```
3. N-Capas.
```
📁 src/main/java/com/proyecto
├── 📁 presentation      // Capa 1: Interactúa con el cliente (Web).
│   ├── 📁 controller
│   └── 📁 dto
│
├── 📁 service           // Capa 2: Lógica de negocio centralizada.
│   ├── 📁 admin         // Lógica de administración
│   ├── 📁 ai            // Lógica del motor RAG
│   └── 📁 document      // Lógica de procesamiento de archivos
│
├── 📁 data              // Capa 3: Persistencia y servicios externos (Base de todo).
│   ├── 📁 entity        // Entidades JPA (usualmente viajan hasta la presentación)
│   ├── 📁 repository    // Interfaces Spring Data JPA
│   └── 📁 client        // Clientes HTTP (Llamadas a la API del LLM o S3)
│
├── 📁 security          // Capa transversal
├── 📁 exception         // Capa transversal
└── 📁 config            // Capa transversal
```

## Decisión
Se opta por **Clean Architecture** con un desacoplamiento en capas de aplicacion, dominio e infraestructura. La autenticacion con proveedor externo quedara a discusiones futura, sin embargo tomaremos como base la autenticación con **Microsoft Identity Platform** (Azure AD) usando **OAuth 2.0** y **OpenID Connect**.

```
-------------------ARQUITECTURA HEXAGONAL COMPLETA-------------------------

📁 src/main/java/com/tuproyecto (o kotlin)
├── 📁 domain
│   ├── 📁 model         // Entidades puras de negocio (ej. User, Document). ¡Cero anotaciones JPA o Spring aquí!
│   └── 📁 exception     // Excepciones de negocio (ej. InvalidCredentialsException)
│
├── 📁 application
│   ├── 📁 port
│   │   ├── 📁 in        // Interfaces que definen los Casos de Uso (lo que la app ofrece)
│   │   └── 📁 out       // Interfaces de dependencias externas (ej. UserRepository, RagService)
│   ├── 📁 usecase       // Clases que implementan los puertos 'in' y orquestan el negocio
│   ├── 📁 command       // Objetos inmutables de petición que llegan a los use cases
│   └── 📁 exception     // Excepciones de orquestación (ej. ResourceNotFoundException)
│
└── 📁 infrastructure
    ├── 📁 in            // ADAPTADORES DE ENTRADA (Quién llama a tu aplicación)
    │   └── 📁 web       
    │       ├── 📁 controller // Controladores REST
    │       ├── 📁 dto        // Peticiones/Respuestas HTTP
    │       ├── 📁 mapper     // Transforma HTTP DTOs a 'Commands' de la aplicación
    │       └── 📁 exception // Manejador global (ej. GlobalExceptionHandler con @RestControllerAdvice)
    │
    ├── 📁 out           // ADAPTADORES DE SALIDA (A quién llama tu aplicación)
    │   ├── 📁 persistence    // Implementación usando JPA
    │   │   ├── 📁 entity     // Clases con @Entity y @Table (Base de datos relacional)
    │   │   ├── 📁 repository // Interfaces de Spring Data (JpaRepository)
    │   │   ├── 📁 adapter    // Clases que implementan los puertos 'out' usando los repositorios JPA
    │   │   └── 📁 mapper     // Transforma JPA Entities a Domain Models
    │   │
    │   ├── 📁 ai             // Implementación del motor RAG
    │   │   ├── 📁 adapter    // Implementa el puerto 'out' (ej. llamando a un LLM o Vector DB)
    │   │   ├── 📁 dto        // Payloads para APIs de IA externas
    │   │   └── 📁 exception // (OPCIONAL) Errores técnicos del RAG (ej. LlmConnectionException)
    │   │
    │   └── 📁 document       // Servicios de almacenamiento externo de archivos (S3, MinIO)
    │
    ├── 📁 security      // Filtros JWT, SecurityFilterChain, validación de tokens
    └── 📁 config        // Configuración de Beans, inyección manual de dependencias y CORS

```


## Consecuencias
* **Positivo:** Reducimos drásticamente la superficie de ataque al no almacenar credenciales crudas mediante Spring Security.
* **Positivo:** Los usuarios podrian iniciar sesión con sus credenciales corporativas existentes (Single Sign-On).
* **Positivo:** Aprovechamos las políticas de MFA ya configuradas por la organización en Microsoft.
* **Positivo:** La arquitectura desacoplada facilita la escalabilidad y el mantenimiento del sistema.
* **Negativo:** Introducimos un acoplamiento fuerte y dependencia de disponibilidad hacia un servicio externo (Nivel 2 de C4 - System_Ext).
* **Negativo:** Los desarrolladores necesitan entender los flujos de OAuth 2.0 para trabajar en el backend.
* **Negativo:** En ciertos casos se aplicaría sobreingenieria en operaciones CRUD simples, ya que se requeriría un token de acceso para cada operación.