package pe.edu.utp.techlab.course.dto;

import pe.edu.utp.techlab.course.model.Course;

public record CourseResponse(
        Long id,
        String code,
        String title,
        String category,
        Integer credits
) {
    public static CourseResponse from(Course c) {
        return new CourseResponse(c.getId(), c.getCode(), c.getTitle(), c.getCategory(), c.getCredits());
    }
}
