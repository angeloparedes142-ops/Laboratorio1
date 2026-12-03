package pe.edu.utp.techlab.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlab.domain.Categoria;
import pe.edu.utp.techlab.domain.Curso;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.repository.CategoriaRepository;
import pe.edu.utp.techlab.repository.CursoRepository;

import java.util.List;

@Service
public class CourseService {

    private final CursoRepository cursoRepository;
    private final CategoriaRepository categoriaRepository;

    public CourseService(CursoRepository cursoRepository, CategoriaRepository categoriaRepository) {
        this.cursoRepository = cursoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseDto> listarTodos() {
        return cursoRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseDto obtenerPorId(Long id) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        return toDto(curso);
    }

    @Transactional
    public CourseDto crear(CourseInputDto input) {
        String tituloLimpio = input.getTitulo().trim();
        if (cursoRepository.existsByTituloIgnoreCase(tituloLimpio)) {
            throw new DuplicateCourseTitleException(tituloLimpio);
        }
        Categoria categoria = categoriaRepository.findById(input.getCategoriaId())
                .orElseThrow(() -> new CategoryNotFoundException(input.getCategoriaId()));

        Curso curso = new Curso(tituloLimpio, input.getHoras(), categoria);
        Curso guardado = cursoRepository.save(curso);
        return toDto(guardado);
    }

    @Transactional
    public CourseDto actualizar(Long id, CourseInputDto input) {
        Curso existente = cursoRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));

        String tituloLimpio = input.getTitulo().trim();
        if (cursoRepository.existsByTituloIgnoreCaseAndIdNot(tituloLimpio, id)) {
            throw new DuplicateCourseTitleException(tituloLimpio);
        }
        Categoria categoria = categoriaRepository.findById(input.getCategoriaId())
                .orElseThrow(() -> new CategoryNotFoundException(input.getCategoriaId()));

        existente.setTitulo(tituloLimpio);
        existente.setHoras(input.getHoras());
        existente.setCategoria(categoria);

        return toDto(cursoRepository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!cursoRepository.existsById(id)) {
            throw new CourseNotFoundException(id);
        }
        cursoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    private CourseDto toDto(Curso c) {
        return new CourseDto(
                c.getId(),
                c.getTitulo(),
                c.getHoras(),
                c.getCategoria().getId(),
                c.getCategoria().getNombre()
        );
    }
}
