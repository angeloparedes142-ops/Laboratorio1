package pe.edu.utp.techlabweb.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlabweb.dto.CoffeeDto;
import pe.edu.utp.techlabweb.dto.CoffeeInputDto;
import pe.edu.utp.techlabweb.exception.DuplicateResourceException;
import pe.edu.utp.techlabweb.exception.ResourceNotFoundException;
import pe.edu.utp.techlabweb.model.Cafe;
import pe.edu.utp.techlabweb.model.CategoriaCafe;
import pe.edu.utp.techlabweb.repository.CafeRepository;
import pe.edu.utp.techlabweb.repository.CategoriaCafeRepository;

@Service
public class CoffeeService {

    private final CafeRepository cafes;
    private final CategoriaCafeRepository categorias;

    public CoffeeService(CafeRepository cafes, CategoriaCafeRepository categorias) {
        this.cafes = cafes;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<CoffeeDto> obtenerTodos() {
        return cafes.findAllByOrderByIdAsc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CoffeeDto> buscarPorTipo(String tipo) {
        return cafes.findByCategoriaNombreIgnoreCaseOrderByIdAsc(tipo).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaCafe> listarCategorias() {
        return categorias.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public CoffeeDto obtenerPorId(Long id) {
        Cafe cafe = cafes.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Café no encontrado: " + id));
        return toDto(cafe);
    }

    @Transactional(readOnly = true)
    public CoffeeInputDto obtenerParaEditar(Long id) {
        CoffeeDto dto = obtenerPorId(id);
        CoffeeInputDto input = new CoffeeInputDto();
        input.setNombre(dto.nombre());
        input.setDescripcion(dto.descripcion());
        input.setImagen(dto.imagen());
        input.setCategoriaId(dto.categoriaId());
        input.setPrecioDesde(dto.precioDesde());
        input.setPrecioPeque(dto.precioPeque());
        input.setPrecioMediano(dto.precioMediano());
        input.setPrecioGrande(dto.precioGrande());
        return input;
    }

    @Transactional
    public CoffeeDto crear(CoffeeInputDto input) {
        String nombreNormalizado = input.getNombre().trim();
        if (cafes.existsByNombreIgnoreCase(nombreNormalizado)) {
            throw new DuplicateResourceException("Ya existe un café registrado con el nombre: " + nombreNormalizado);
        }
        CategoriaCafe categoria = categorias.findById(input.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + input.getCategoriaId()));

        Cafe cafe = new Cafe();
        aplicarDatos(cafe, input, nombreNormalizado, categoria);
        return toDto(cafes.save(cafe));
    }

    @Transactional
    public CoffeeDto actualizar(Long id, CoffeeInputDto input) {
        Cafe cafe = cafes.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Café no encontrado: " + id));

        String nombreNormalizado = input.getNombre().trim();
        if (cafes.existsByNombreIgnoreCaseAndIdNot(nombreNormalizado, id)) {
            throw new DuplicateResourceException("Ya existe otro café registrado con el nombre: " + nombreNormalizado);
        }
        CategoriaCafe categoria = categorias.findById(input.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + input.getCategoriaId()));

        aplicarDatos(cafe, input, nombreNormalizado, categoria);
        return toDto(cafes.save(cafe));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!cafes.existsById(id)) {
            throw new ResourceNotFoundException("Café no encontrado: " + id);
        }
        cafes.deleteById(id);
    }

    private void aplicarDatos(Cafe cafe, CoffeeInputDto input, String nombre, CategoriaCafe categoria) {
        cafe.setNombre(nombre);
        cafe.setDescripcion(input.getDescripcion().trim());
        String img = (input.getImagen() == null || input.getImagen().isBlank())
                ? "/imagenes/cafee.jpg"
                : input.getImagen().trim();
        cafe.setImagen(img);
        cafe.setCategoria(categoria);
        BigDecimal precioBase = input.getPrecioDesde();
        cafe.setPrecioDesde(precioBase);
        String precioFormateado = formatearSoles(precioBase);
        cafe.setPrecioPeque(blankOrDefault(input.getPrecioPeque(), "-"));
        cafe.setPrecioMediano(blankOrDefault(input.getPrecioMediano(), precioFormateado));
        cafe.setPrecioGrande(blankOrDefault(input.getPrecioGrande(), "-"));
    }

    private String blankOrDefault(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    private String formatearSoles(BigDecimal amount) {
        DecimalFormat df = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return "S/ " + df.format(amount);
    }

    private CoffeeDto toDto(Cafe c) {
        return new CoffeeDto(
                c.getId(),
                c.getNombre(),
                c.getDescripcion(),
                c.getImagen(),
                c.getCategoria().getId(),
                c.getCategoria().getNombre(),
                c.getCategoria().getEtiqueta(),
                c.getPrecioDesde(),
                c.getPrecioPeque(),
                c.getPrecioMediano(),
                c.getPrecioGrande()
        );
    }
}
