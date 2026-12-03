package pe.edu.utp.techlab.course.dto;

import java.util.Map;

/**
 * Reto de aplicación (Sección 16): DTO de lectura para GET /api/v1/cursos/resumen.
 */
public record CourseSummaryResponse(
        long totalCursos,
        Map<String, Long> porCategoria
) {}
