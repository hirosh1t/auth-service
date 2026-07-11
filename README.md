# auth-service — REST API con Spring Boot 3 + JWT

Microservicio completo de autenticación y autorización basado en **arquitectura hexagonal**, desarrollado como desafío técnico personal para demostrar conocimiento de buenas prácticas en el ecosistema Java/Spring.

---

## Stack Tecnológico

| Tecnología | Versión | Propósito |
|---|---|---|
| Java | 21 | Lenguaje principal |
| Spring Boot | 3.3.2 | Framework base |
| Spring Security | 6.x | Autenticación y autorización |
| JJWT | 0.12.3 | Generación/validación de tokens JWT |
| Spring Data JPA | 3.x | Capa de persistencia |
| H2 Database | Runtime | Base de datos en memoria |
| Lombok | Latest | Reducción de boilerplate |
| JUnit 5 + Mockito | Latest | Tests unitarios |
| Docker | — | Containerización |

---

## Arquitectura Hexagonal

El proyecto sigue la arquitectura hexagonal (Ports & Adapters), separando el núcleo de negocio de los detalles de infraestructura:

```
src/main/java/com/challenge/authservice/
│
├── domain/                          # Núcleo del negocio (sin dependencias externas)
│   ├── model/                       # Entidades de dominio: User, Role, RoleName
│   └── exception/                   # Excepciones de dominio
│
├── application/                     # Capa de aplicación (casos de uso)
│   ├── port/
│   │   ├── in/                      # Puertos de entrada (interfaces de casos de uso)
│   │   │   ├── AuthUseCase.java
│   │   │   └── UserUseCase.java
│   │   └── out/                     # Puertos de salida (interfaces de repositorios)
│   │       ├── UserRepositoryPort.java
│   │       └── RoleRepositoryPort.java
│   ├── dto/                         # DTOs: LoginRequest, RegisterRequest, AuthResponse, UserResponse
│   └── service/                     # Implementaciones de casos de uso
│       ├── AuthService.java
│       └── UserService.java
│
└── infrastructure/                  # Adaptadores (detalles técnicos)
    ├── adapter/
    │   ├── in/web/                  # Adaptadores de entrada: REST Controllers
    │   │   ├── AuthController.java
    │   │   ├── UserController.java
    │   │   └── GlobalExceptionHandler.java
    │   └── out/persistence/         # Adaptadores de salida: JPA
    │       ├── entity/              # Entidades JPA
    │       ├── repository/          # Spring Data Repositories
    │       ├── mapper/              # Mappers dominio <-> entidad
    │       ├── UserPersistenceAdapter.java
    │       └── RolePersistenceAdapter.java
    ├── security/                    # JWT Filter, UserDetailsService, JwtUtil
    └── config/                      # SecurityConfig, DataInitializer, UserOwnershipChecker
```

---

## Endpoints de la API

### Autenticación (público)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/auth/register` | Registrar nuevo usuario |
| `POST` | `/api/auth/login` | Iniciar sesión y obtener JWT |

### Usuarios (requiere JWT)

| Método | Endpoint | Roles requeridos | Descripción |
|--------|----------|------------------|-------------|
| `GET` | `/api/users` | `ADMIN` | Listar todos los usuarios |
| `GET` | `/api/users/me` | Autenticado | Perfil del usuario actual |
| `GET` | `/api/users/{id}` | `ADMIN` o propietario | Obtener usuario por ID |
| `DELETE` | `/api/users/{id}` | `ADMIN` | Eliminar usuario |

---

## Roles disponibles

- `ROLE_USER` — usuario estándar (asignado por defecto al registrarse)
- `ROLE_ADMIN` — administrador con acceso total
- `ROLE_MODERATOR` — rol intermedio

---

## Ejecución local

### Prerrequisitos
- Java 21+
- Maven 3.9+

```bash
# Clonar el repositorio
cd auth-service

# Compilar y ejecutar
./mvnw spring-boot:run
```

La API estará disponible en `http://localhost:8080`.
La consola H2 estará disponible en `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:authdb`).

---

## Ejecución con Docker

```bash
# Construir la imagen
docker build -t auth-service .

# Ejecutar con docker-compose
docker-compose up -d

# Ver logs
docker-compose logs -f auth-service

# Detener
docker-compose down
```

---

## Ejemplos de uso

### Registrar usuario
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "email": "john@example.com",
    "password": "secret123"
  }'
```

### Registrar admin
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@example.com",
    "password": "admin123",
    "roles": ["ADMIN"]
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "secret123"
  }'
```

### Acceder a endpoint protegido
```bash
curl http://localhost:8080/api/users/me \
  -H "Authorization: Bearer <TOKEN>"
```

---

## Respuestas de la API

### AuthResponse (login/register exitoso)
```json
{
  "token": "eyJhbGci...",
  "type": "Bearer",
  "id": 1,
  "username": "john",
  "email": "john@example.com",
  "roles": ["ROLE_USER"]
}
```

### Error de validación
```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "email": "Email must be valid",
    "password": "Password must be at least 6 characters"
  },
  "timestamp": "2025-01-01T12:00:00"
}
```

---

## Tests

```bash
# Ejecutar todos los tests
./mvnw test

# Con reporte de cobertura
./mvnw test jacoco:report
```

---

## Variables de entorno

| Variable | Descripción | Default |
|----------|-------------|---------|
| `JWT_SECRET` | Clave secreta para firmar tokens (mín. 256 bits) | `my-super-secret-key-...` |
| `JWT_EXPIRATION_MS` | Expiración del token en ms | `86400000` (24h) |

---

## Principios y buenas prácticas aplicadas

- **Arquitectura Hexagonal** — separación total entre dominio e infraestructura
- **Clean Code** — nombres descriptivos, métodos pequeños, responsabilidad única
- **SOLID** — especialmente Single Responsibility y Dependency Inversion
- **Stateless Authentication** — JWT sin estado de sesión en servidor
- **BCrypt** — contraseñas hasheadas con salt aleatorio
- **Validación en capa de entrada** — `@Valid` + Bean Validation
- **Global Exception Handling** — respuestas de error estandarizadas
- **Docker multi-stage build** — imagen mínima y segura
- **Non-root container** — seguridad en ejecución Docker

---

## Autor

Desarrollado como desafío técnico personal — demostración de habilidades en Spring Boot 3, Spring Security, JWT y arquitectura limpia.
