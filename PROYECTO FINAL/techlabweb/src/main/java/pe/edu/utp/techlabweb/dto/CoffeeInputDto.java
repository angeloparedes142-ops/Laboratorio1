package pe.edu.utp.techlabweb.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class CoffeeInputDto {

    @NotBlank(message = "El nombre del café es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 255, message = "La descripción no debe superar los 255 caracteres")
    private String descripcion;

    @Size(max = 255, message = "La ruta de imagen no debe superar los 255 caracteres")
    private String imagen = "/imagenes/cafee.jpg";

    @NotNull(message = "La categoría es obligatoria")
    private Long categoriaId;

    @NotNull(message = "El precio base es obligatorio")
    @DecimalMin(value = "1.00", message = "El precio debe ser al menos S/ 1.00")
    private BigDecimal precioDesde;

    @Size(max = 20, message = "Máximo 20 caracteres")
    private String precioPeque = "-";

    @Size(max = 20, message = "Máximo 20 caracteres")
    private String precioMediano = "-";

    @Size(max = 20, message = "Máximo 20 caracteres")
    private String precioGrande = "-";

    public CoffeeInputDto() {
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public BigDecimal getPrecioDesde() { return precioDesde; }
    public void setPrecioDesde(BigDecimal precioDesde) { this.precioDesde = precioDesde; }
    public String getPrecioPeque() { return precioPeque; }
    public void setPrecioPeque(String precioPeque) { this.precioPeque = precioPeque; }
    public String getPrecioMediano() { return precioMediano; }
    public void setPrecioMediano(String precioMediano) { this.precioMediano = precioMediano; }
    public String getPrecioGrande() { return precioGrande; }
    public void setPrecioGrande(String precioGrande) { this.precioGrande = precioGrande; }
}
