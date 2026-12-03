package pe.edu.utp.techlab.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CourseInputDto {

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 120, message = "El título debe tener entre 3 y 120 caracteres")
    private String titulo;

    @NotNull(message = "Las horas son obligatorias")
    @Min(value = 1, message = "Mínimo 1 hora")
    @Max(value = 500, message = "Máximo 500 horas")
    private Integer horas;

    @NotNull(message = "La categoría es obligatoria")
    private Long categoriaId;

    public CourseInputDto() {
    }

    public CourseInputDto(String titulo, Integer horas, Long categoriaId) {
        this.titulo = titulo;
        this.horas = horas;
        this.categoriaId = categoriaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Integer getHoras() {
        return horas;
    }

    public void setHoras(Integer horas) {
        this.horas = horas;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }
}
