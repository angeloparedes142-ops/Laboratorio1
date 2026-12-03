# UTP TechLab - Semana 16: Integración MVC y REST

Proyecto Spring Boot 4.1.2 con Java 25 LTS que integra una interfaz web responsiva (Thymeleaf + Bootstrap) y una API REST protegida con JWT Bearer sobre una capa de servicio compartida (`CourseService`) y persistencia en MySQL 8.4 con migraciones Flyway (V1 a V4).

## 1. Requisitos
- **JDK 25 LTS**
- **Maven Wrapper** (`./mvnw` en Linux/macOS o `.\mvnw.cmd` en Windows)
- **MySQL 8.4 LTS** (levantado mediante Docker Compose en `127.0.0.1:3306`)
- **Python 3** (para ejecutar `scripts/probar_jwt.py`)

### Levantar MySQL y distinguir esquemas
- `techlab`: esquema principal de demostración y desarrollo local.
- `techlab_test`: esquema aislado para la suite de pruebas de integración (`clean verify`).

```bash
docker compose up -d mysql
docker compose ps mysql
```

Crea ambos esquemas y otorga privilegios al usuario `techlab` desde MySQL (`root`):
```sql
CREATE DATABASE IF NOT EXISTS techlab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS techlab_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON techlab.* TO 'techlab'@'%';
GRANT ALL PRIVILEGES ON techlab_test.* TO 'techlab'@'%';
FLUSH PRIVILEGES;
```

## 2. Configuración
Define las siguientes variables de entorno en tu terminal privada (sin guardar valores reales en el repositorio):

| Variable | Propósito |
| :--- | :--- |
| `TECHLAB_DB_URL` | URL JDBC (`jdbc:mysql://127.0.0.1:3306/techlab?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`) |
| `TECHLAB_DB_USER` | Usuario de base de datos (por defecto `techlab`) |
| `TECHLAB_DB_PASSWORD` | Contraseña del usuario de base de datos |
| `TECHLAB_ROOT_PASSWORD` | Contraseña `root` para Docker Compose MySQL |
| `TECHLAB_JWT_SECRET_B64` | Clave secreta HMAC-SHA256 codificada en Base64 (mínimo 256 bits / 32 bytes) |
| `TECHLAB_ADMIN_PASSWORD` | Contraseña inicial para la cuenta administradora (`admin`) |
| `TECHLAB_STUDENT_PASSWORD` | Contraseña inicial para la cuenta estudiante (`student`) |

**Cuentas de demostración (perfil `lab`):**
- Administrador (rol `ADMIN`): usuario `admin` (contraseña en `TECHLAB_ADMIN_PASSWORD`)
- Estudiante (rol `USER`): usuario `student` (contraseña en `TECHLAB_STUDENT_PASSWORD`)

> **Nota sobre el perfil `lab`:** Activa `SPRING_PROFILES_ACTIVE=lab` únicamente en la terminal de trabajo/demostración para habilitar `server.address=127.0.0.1` y la semilla inicial de usuarios (`LabUserSeeder`). **No** actives `lab` en la terminal de pruebas (`clean verify`).

## 3. Ejecución

### A. Suite de regresión y empaquetado JAR (Terminal de pruebas)
```bash
unset SPRING_PROFILES_ACTIVE
export TECHLAB_TEST_DB_URL='jdbc:mysql://127.0.0.1:3306/techlab_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
export TECHLAB_DB_URL="$TECHLAB_TEST_DB_URL"
./mvnw clean verify
```
Esto ejecuta `JwtSecurityIntegrationTests` y genera `target/techlab.jar`.

### B. Arranque del paquete JAR (Terminal de trabajo)
```bash
export TECHLAB_DB_URL='jdbc:mysql://127.0.0.1:3306/techlab?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
export SPRING_PROFILES_ACTIVE=lab
java -jar target/techlab.jar
```
- **URL local web:** `http://127.0.0.1:8080/cursos`
- **Comprobación REST (en otra terminal):**
  ```bash
  python3 scripts/probar_jwt.py
  ```

### C. Identificación de commit
Después de guardar tus cambios en Git, registra el hash corto en la entrega:
```bash
git status --short
git rev-parse --short HEAD
```
