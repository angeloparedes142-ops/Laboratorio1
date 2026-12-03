# TechLab Web - Semana 13 (Spring Security)

Proyecto completo correspondiente a la **Guía de Laboratorio Semana 13 - Marcos de Desarrollo Web (UTP)**, incluyendo el **Reto de aplicación (`/perfil`)**.

## Requisitos previos
- **Java 25 LTS**
- **Maven 3.9+** (o wrapper `./mvnw`)
- **Docker** (para levantar MySQL 8.4 LTS)

## Ejecución rápida

1. **Levantar la base de datos MySQL 8.4:**
   ```bash
   docker compose up -d mysql
   ```

2. **Configurar variables de entorno requeridas (obligatorio para iniciar):**
   - **Linux / macOS / Git Bash:**
     ```bash
     export APP_DEMO_USERNAME='docente'
     export APP_DEMO_PASSWORD='Laboratorio-S13-Temporal!'
     ```
   - **Windows PowerShell:**
     ```powershell
     $env:APP_DEMO_USERNAME='docente'
     $env:APP_DEMO_PASSWORD='Laboratorio-S13-Temporal!'
     ```

3. **Ejecutar pruebas automatizadas (Web, API, CSRF y Reto `/perfil`):**
   ```bash
   mvn clean test
   ```

4. **Ejecutar la aplicación:**
   ```bash
   mvn spring-boot:run
   ```
