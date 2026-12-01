package pe.edu.utp.techlabweb.dto;

public record PostreDto(
    Long id,
    String nombre,
    String descripcion,
    Double precio,
    String imagen,
    String ingredientes,
    Integer calorias,
    String tamano,
    String disponibilidad
) {}
