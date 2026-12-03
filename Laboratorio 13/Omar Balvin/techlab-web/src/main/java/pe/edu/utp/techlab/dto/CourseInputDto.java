package pe.edu.utp.techlab.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CourseInputDto {

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @NotNull(message = "Las horas son obligatorias")
    @Min(value = 1, message = "Las horas deben ser mayores a 0")
    private Integer horas;

    @NotNull(message = "La categoría es obligatoria")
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
