package pe.edu.utp.techlab.dto;

public class CategorySummaryDto {
    private String categoriaNombre;
    private Long cantidadCursos;

    public CategorySummaryDto(String categoriaNombre, Long cantidadCursos) {
        this.categoriaNombre = categoriaNombre;
        this.cantidadCursos = cantidadCursos;
    }

    public String getCategoriaNombre() { return categoriaNombre; }
    public Long getCantidadCursos() { return cantidadCursos; }
}
