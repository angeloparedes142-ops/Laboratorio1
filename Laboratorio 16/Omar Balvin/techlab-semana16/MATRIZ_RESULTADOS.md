# Matriz de Resultados y Diagnóstico - Semana 16

## Punto de control (Sesión 31)
- **Uso de `CourseService`:** Tanto `CourseViewController` (MVC) como `CourseController` (REST) inyectan `CourseService` por constructor y delegan en `listarTodos()`, `obtenerPorId(id)` y `crear(input)`. De este modo, la validación de título duplicado (`existsByTituloIgnoreCase`) y la búsqueda de categoría (`categoriaRepository.findById`) no se duplican.
- **Diagnóstico si se guarda por REST pero no aparece en web:** Si `POST /api/v1/cursos` devuelve `201` pero `/cursos/{id}` en web devuelve redirección o no muestra el curso, la primera capa a revisar es **Datos / Configuración** (verificar que ambos canales/instancias apunten al mismo `TECHLAB_DB_URL` y esquema `techlab` en lugar de `techlab_test`, o revisar si la transacción quedó sin confirmar).

## Reto de consolidación (Sesión 32)
- **Justificación del caso `409 Conflict`:** El test `tituloDuplicadoEnApiDevuelve409YConservaOriginal` verifica la **regla de negocio de unicidad en la capa de Servicio** (`CourseService.crear` lanza `DuplicateCourseTitleException` -> `409`). Esto no lo cubre el `400` del cuerpo vacío `{}` (que detiene la petición antes en la capa de Controlador/Bean Validation `@NotBlank`/`@NotNull`) ni el `403` de `USER` (que detiene la petición aún antes en la capa de Seguridad).

## Matriz de verificación (Paso 9)

| Caso | Resultado esperado | Resultado y evidencia |
| :--- | :--- | :--- |
| **D1 Migraciones** | Versiones 1 a 4 exitosas en `techlab`. | *Completar tras ejecutar consulta en `flyway_schema_history` (V1..V4 con `success = 1`).* |
| **W1 Roles web** | Catálogo 200; formulario anónimo 302; USER autenticado 403. | *Completar con códigos HTTP observados en `http://127.0.0.1:8080`.* |
| **W2 Registro web** | ID persistido, categoría correcta y sin duplicar el título. | *Completar con el ID del curso `TechLab S16 01` y resultado SQL.* |
| **W3 CSRF** | La prueba de POST web sin CSRF devuelve 403. | *Verificado en `JwtSecurityIntegrationTests#webRolesYProteccionCsrf` -> 403.* |
| **A1 Identidad y rol** | API sin token 401; lectura 200 con USER; escritura de USER 403. | *Completar con salida de `scripts/probar_jwt.py`.* |
| **A2 Validación** | POST de ADMIN con `{}` devuelve 400. | *Completar con salida de `scripts/probar_jwt.py` (`POST vacío {}: 400`).* |
| **T1 Regresión** | Suite sin fallos; creado 201, editado 200, eliminado 204 y luego 404 en la prueba. | *Completar con resumen de `target/surefire-reports` tras `./mvnw clean verify`.* |
| **J1 Paquete** | Arranque con `java -jar`; coincide el mismo ID en web y REST. | *Completar tras arrancar `java -jar target/techlab.jar` y consultar el mismo ID.* |
