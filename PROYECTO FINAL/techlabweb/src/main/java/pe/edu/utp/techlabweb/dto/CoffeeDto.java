package pe.edu.utp.techlabweb.dto;

import java.math.BigDecimal;

public record CoffeeDto(
    Long id,
    String nombre,
    String descripcion,
    String imagen,
    Long categoriaId,
    String categoriaNombre,
    String categoriaEtiqueta,
    BigDecimal precioDesde,
    String precioPeque,
    String precioMediano,
    String precioGrande
) {}
