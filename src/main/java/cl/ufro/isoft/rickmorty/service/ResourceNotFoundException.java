package cl.ufro.isoft.rickmorty.service;

/**
 * Excepción lanzada cuando un recurso solicitado no existe o no tiene resultados.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
