package pe.edu.utp.techlab.service;

public class CourseNotFoundException extends RuntimeException {
    public CourseNotFoundException(Long id) {
        super("No existe el curso con ID: " + id);
    }
}
