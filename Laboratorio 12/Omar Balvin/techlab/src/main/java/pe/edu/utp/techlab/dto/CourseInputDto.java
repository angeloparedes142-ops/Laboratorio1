package pe.edu.utp.techlab.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CourseInputDto {

    @NotBlank(message = "{course.titulo.notblank}")
    @Size(min = 3, max = 100, message = "{course.titulo.size}")
    private String titulo;

    @NotNull(message = "Las horas son obligatorias.")
    @Min(value = 1, message = "{course.horas.min}")
    @Max(value = 500, message = "{course.horas.max}")
    private Integer horas;

    @NotNull(message = "{course.categoriaId.notnull}")
    private Long categoriaId;

    public CourseInputDto() {}

    public CourseInputDto(String titulo, Integer horas, Long categoriaId) {
        this.titulo = titulo;
        this.horas = horas;
        this.categoriaId = categoriaId;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getHoras() { return horas; }
    public void setHoras(Integer horas) { this.horas = horas; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
}
