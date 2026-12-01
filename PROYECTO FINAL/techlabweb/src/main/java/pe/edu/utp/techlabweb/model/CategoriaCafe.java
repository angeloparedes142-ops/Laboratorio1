package pe.edu.utp.techlabweb.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias_cafe")
public class CategoriaCafe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(nullable = false, length = 30)
    private String etiqueta;

    protected CategoriaCafe() {
    }

    public CategoriaCafe(String nombre, String etiqueta) {
        this.nombre = nombre;
        this.etiqueta = etiqueta;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
