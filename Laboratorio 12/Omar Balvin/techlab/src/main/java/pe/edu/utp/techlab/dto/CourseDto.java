package pe.edu.utp.techlab.dto;

public class CourseDto {
    private Long id;
    private String titulo;
    private Integer horas;
    private Long categoriaId;
    private String categoriaNombre;

    public CourseDto() {}

    public CourseDto(Long id, String titulo, Integer horas, Long categoriaId, String categoriaNombre) {
        this.id = id;
        this.titulo = titulo;
        this.horas = horas;
        this.categoriaId = categoriaId;
        this.categoriaNombre = categoriaNombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getHoras() { return horas; }
    public void setHoras(Integer horas) { this.horas = horas; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }
}
