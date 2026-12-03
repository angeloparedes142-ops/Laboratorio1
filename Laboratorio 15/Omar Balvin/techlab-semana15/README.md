# TechLab - Semana 15: Protección de API REST con Spring Security y JWT

Proyecto completo estructurado según la **Guía de Laboratorio Semana 15** (Java 25 LTS, Spring Boot 4.1.2, Spring Security 7.1.2).

## Arquitectura del Proyecto
- `pe.edu.utp.techlab.config`: `JwtConfig` (encoder/decoder HS256 y validadores `iss`, `aud`, `iat`, `exp`, `sub`, `roles`) y `SecurityConfig` (dos cadenas independientes `@Order(1)` API Stateless Bearer y `@Order(2)` Web con sesión y CSRF).
- `pe.edu.utp.techlab.security.dto`: `LoginRequest` y `TokenResponse`.
- `pe.edu.utp.techlab.security.service`: `TokenService` (emisión JWT con TTL 600s) y `JpaUserDetailsService`.
- `pe.edu.utp.techlab.security.model` y `repository`: `UserAccount` y `UserAccountRepository`.
- `pe.edu.utp.techlab.controller`: `TokenController` (`POST /api/v1/auth/token`), `CourseRestController` (`/api/v1/cursos` + `/api/v1/cursos/resumen`), `CourseWebController` y `AuthWebController`.
- `pe.edu.utp.techlab.course`: `Course`, `CourseRepository`, `CourseService`, `CourseRequest`, `CourseResponse`, `CourseSummaryResponse`.
- `scripts/probar_jwt.py`: Cliente local Python sin exposición de credenciales.

## Ejecución rápida (PowerShell)
```powershell
docker compose up -d mysql

$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:TECHLAB_JWT_SECRET_B64 = [Convert]::ToBase64String($bytes)
[Array]::Clear($bytes, 0, $bytes.Length)

$env:TECHLAB_TEST_DB_URL = "jdbc:mysql://127.0.0.1:3306/techlab_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:TECHLAB_DB_URL = $env:TECHLAB_TEST_DB_URL
./mvnw.cmd clean test

$env:TECHLAB_DB_URL = "jdbc:mysql://127.0.0.1:3306/techlab?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:SPRING_PROFILES_ACTIVE = "lab"
./mvnw.cmd spring-boot:run
```
