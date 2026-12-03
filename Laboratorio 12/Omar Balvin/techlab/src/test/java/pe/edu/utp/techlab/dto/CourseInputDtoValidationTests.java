package pe.edu.utp.techlab.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CourseInputDtoValidationTests {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void cuandoDtoEsValido_noHayViolaciones() {
        CourseInputDto dto = new CourseInputDto("Java Avanzado", 40, 1L);
        Set<ConstraintViolation<CourseInputDto>> violations = validator.validate(dto);
        assertThat(violations).isEmpty();
    }

    @Test
    void cuandoTituloEsBlanco_generaViolacion() {
        CourseInputDto dto = new CourseInputDto("", 40, 1L);
        Set<ConstraintViolation<CourseInputDto>> violations = validator.validate(dto);
        assertThat(violations).hasSize(2); // NotBlank and Size
    }

    @Test
    void cuandoHorasFueraDeRango_generaViolaciones() {
        CourseInputDto dto = new CourseInputDto("Curso Test", 0, 1L);
        Set<ConstraintViolation<CourseInputDto>> violations = validator.validate(dto);
        assertThat(violations).hasSize(1);
    }
}
