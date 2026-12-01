# Coffee Avengers — TechLab (Semanas 14, 15 y 16)

Aplicación web híbrida **Spring Boot (MVC + REST)** con **usuarios persistentes en MySQL**, **BCrypt**, **control de acceso por roles (`USER` / `ADMIN`)**, **sesión web con CSRF**, **API stateless con JWT Bearer**, **migraciones Flyway (`V1` a `V4`)** y empaquetado ejecutable `target/techlab.jar`.

> Las vistas HTML independientes de cada integrante (`index.html`, `postres.html`, `pedidos.html`, `promociones.html`, `reservaciones.html`, `usuario.html`) se conservan intactas; el catálogo de café (`coffe.html`) se integró dinámicamente con MySQL, roles y API REST compartiendo `CoffeeService`.

---

## 1. Requisitos

- **JDK 21 LTS o superior** (`java -version`; compatible con JDK 21 y JDK 25)
- **Maven Wrapper** incluido (`./mvnw` en Linux/macOS o `.\mvnw.cmd` en PowerShell)
- **Docker Compose** + **MySQL 8.4 LTS** (publicado solo en `127.0.0.1:3306`)
- **Python 3** (opcional, para ejecutar `scripts/probar_jwt.py`)

### Separación de bases de datos
- `techlab`: base de datos de trabajo y demostración (perfil `lab`).
- `techlab_test`: base de datos aislada exclusiva para pruebas automatizadas (perfil `test`). Si `TECHLAB_TEST_DB_URL` no está definida, el perfil `test` ejecuta las mismas migraciones `V1`–`V4` en H2 modo MySQL para permitir verificación local rápida sin alterar `techlab`.

### Levantar MySQL 8.4 local
```powershell
$env:TECHLAB_DB_PASSWORD = 'tu-clave-db-local'
$env:TECHLAB_ROOT_PASSWORD = 'tu-clave-root-local'
docker compose up -d mysql
docker compose ps mysql
```

Crear la base aislada de pruebas (una sola vez):
```sql
CREATE DATABASE IF NOT EXISTS techlab_test
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
GRANT ALL PRIVILEGES ON techlab_test.* TO 'techlab'@'%';
```

---

## 2. Configuración (variables de entorno sin valores en Git)

| Variable | Propósito | Dónde usar |
| :--- | :--- | :--- |
| `TECHLAB_DB_URL` | URL JDBC hacia `techlab` | Arranque normal / `lab` |
| `TECHLAB_TEST_DB_URL` | URL JDBC hacia `techlab_test` | Terminal de pruebas (`test`) |
| `TECHLAB_DB_USER` | Usuario MySQL (por defecto `techlab`) | Ambos entornos |
| `TECHLAB_DB_PASSWORD` | Contraseña del usuario MySQL | Ambos entornos |
| `TECHLAB_JWT_SECRET_B64` | Clave secreta HS256 en Base64 (≥ 32 bytes) | Ambos entornos |
| `TECHLAB_ADMIN_USER` | Nombre de cuenta admin (por defecto `admin`) | Solo perfil `lab` |
| `TECHLAB_ADMIN_PASSWORD` | Contraseña de `admin` (12 a 72 bytes UTF-8) | Solo perfil `lab` |
| `TECHLAB_STUDENT_USER` | Nombre de cuenta usuario (por defecto `estudiante`) | Solo perfil `lab` |
| `TECHLAB_STUDENT_PASSWORD` | Contraseña de `estudiante` (12 a 72 bytes UTF-8) | Solo perfil `lab` |

> **Importante:** Activa `SPRING_PROFILES_ACTIVE=lab` **solo** en tu equipo local para sembrar cuentas de laboratorio y limitar el servidor a `127.0.0.1`. Nunca actives `lab` en pruebas ni en producción.

---

## 3. Ejecución: pruebas, empaquetado JAR y arranque

### 3.1 Suite completa y construcción del JAR (terminal de pruebas)
```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
$env:TECHLAB_TEST_DB_URL = 'jdbc:mysql://127.0.0.1:3306/techlab_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:TECHLAB_DB_URL = $env:TECHLAB_TEST_DB_URL
.\mvnw.cmd clean verify
```
Verifica `BUILD SUCCESS` y la generación de `target/techlab.jar` con `BOOT-INF/classes/` y `BOOT-INF/lib/`:
```powershell
jar --list --file target/techlab.jar
```

### 3.2 Arranque rápido para demostración / exposición (recomendado)
En PowerShell, ejecuta un solo comando (no guarda contraseñas en Git):
```powershell
.\scripts\arrancar.ps1
```
- **Si XAMPP / MySQL está corriendo en `127.0.0.1:3306`:** crea automáticamente la base `techlab` (`createDatabaseIfNotExist=true`), aplica Flyway `V1`–`V4` y siembra `admin`/`estudiante`.
- **Si la PC de exposición no tiene XAMPP ni MySQL:** el script detecta que el puerto `3306` no está activo (o puedes forzarlo con `.\scripts\arrancar.ps1 -SinMysql`) y arranca con el perfil portable `lab,local` (base embebida persistente en `./data/techlab_local` en modo MySQL con las mismas migraciones `V1`–`V4`).

### 3.3 Arranque manual desde el JAR (terminal de trabajo)
```powershell
$env:TECHLAB_DB_URL = 'jdbc:mysql://127.0.0.1:3306/techlab?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:TECHLAB_DB_USER = 'techlab'
$env:TECHLAB_ADMIN_USER = 'admin'
$env:TECHLAB_STUDENT_USER = 'estudiante'
$a = Read-Host 'Clave admin (12-72 bytes)' -AsSecureString
$b = Read-Host 'Clave estudiante (12-72 bytes)' -AsSecureString
$env:TECHLAB_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $a).Password
$env:TECHLAB_STUDENT_PASSWORD = [System.Net.NetworkCredential]::new('', $b).Password
$env:TECHLAB_JWT_SECRET_B64 = [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
$env:SPRING_PROFILES_ACTIVE = 'lab'

java -jar target/techlab.jar
```

URL local (usa siempre `127.0.0.1`, no mezcles con `localhost`):
- Web catálogo Café: `http://127.0.0.1:8080/coffe`
- Login: `http://127.0.0.1:8080/login`
- Perfil privado: `http://127.0.0.1:8080/perfil`

### 3.3 Comprobación REST + JWT
En otra terminal:
```powershell
py scripts/probar_jwt.py
```

---

## 4. Contrato de acceso y matriz de verificación

| Caso | Comprobación | Resultado esperado |
| :--- | :--- | :--- |
| **D1** | Flyway `V1` a `V4` en `techlab` | 4 migraciones exitosas |
| **W1** | `GET /coffe` anónimo; `GET /coffe/nuevo` anónimo; `GET /coffe/nuevo` como `USER` | `200`, `302` a `/login`, `403` |
| **W2** | Registro web `ADMIN` en `/coffe/nuevo` y reintento con título duplicado | ID persistido, categoría correcta, rechazo de duplicado |
| **W3** | `POST /coffe` sin token CSRF | `403` |
| **A1** | `GET /api/v1/cafes` sin token; lectura con Bearer `USER`; `POST` con Bearer `USER` | `401`, `200`, `403` |
| **A2** | `POST /api/v1/cafes` con `{}` como `ADMIN`; duplicado como `ADMIN` | `400`, `409` sin alterar registro original |
| **T1** | `.\mvnw.cmd clean verify` | `BUILD SUCCESS`; flujo `201 -> 200 -> 204 -> 404` y `409` en verde |
| **J1** | `java -jar target/techlab.jar` | Mismo ID visible en `/coffe/{id}`, MySQL y `/api/v1/cafes/{id}` |

---

## 5. Consideraciones fuera del laboratorio (Producción)

- Activar **HTTPS/TLS** tanto en el servidor web como en la conexión JDBC a MySQL (eliminar `useSSL=false` y `allowPublicKeyRetrieval=true`).
- Gestionar credenciales y claves JWT mediante un **gestor de secretos** (Vault / Cloud Secret Manager) con rotación controlada.
- **No activar** el perfil `lab` ni sembrar cuentas desde variables de entorno.
- Incorporar revocación inmediata de sesiones/tokens, política de contraseñas, auditoría de cuentas y protección contra fuerza bruta (*rate limiting*).
