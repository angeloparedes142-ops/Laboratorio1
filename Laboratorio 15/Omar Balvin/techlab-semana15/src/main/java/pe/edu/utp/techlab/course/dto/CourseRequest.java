package pe.edu.utp.techlab.course.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 60) String category,
        @NotNull @Min(1) @Max(10) Integer credits
) {}
