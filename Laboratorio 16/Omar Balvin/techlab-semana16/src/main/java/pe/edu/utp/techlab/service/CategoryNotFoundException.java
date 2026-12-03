package pe.edu.utp.techlab.service;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(Long id) {
        super("No existe la categoría con ID: " + id);
    }
}
