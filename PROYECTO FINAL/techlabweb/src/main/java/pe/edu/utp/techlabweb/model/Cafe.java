package pe.edu.utp.techlabweb.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "cafes")
public class Cafe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, length = 255)
    private String descripcion;

    @Column(nullable = false, length = 255)
    private String imagen;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaCafe categoria;

    @Column(name = "precio_desde", nullable = false, precision = 8, scale = 2)
    private BigDecimal precioDesde;

    @Column(name = "precio_peque", nullable = false, length = 20)
    private String precioPeque;

    @Column(name = "precio_mediano", nullable = false, length = 20)
    private String precioMediano;

    @Column(name = "precio_grande", nullable = false, length = 20)
    private String precioGrande;

    public Cafe() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public CategoriaCafe getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaCafe categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getPrecioDesde() {
        return precioDesde;
    }

    public void setPrecioDesde(BigDecimal precioDesde) {
        this.precioDesde = precioDesde;
    }

    public String getPrecioPeque() {
        return precioPeque;
    }

    public void setPrecioPeque(String precioPeque) {
        this.precioPeque = precioPeque;
    }

    public String getPrecioMediano() {
        return precioMediano;
    }

    public void setPrecioMediano(String precioMediano) {
        this.precioMediano = precioMediano;
    }

    public String getPrecioGrande() {
        return precioGrande;
    }

    public void setPrecioGrande(String precioGrande) {
        this.precioGrande = precioGrande;
    }
}
