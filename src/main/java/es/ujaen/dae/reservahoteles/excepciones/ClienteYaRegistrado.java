
package es.ujaen.dae.reservahoteles.excepciones;

/**
 *
 * @author ajrueda
 */
public class ClienteYaRegistrado extends RuntimeException {
    public ClienteYaRegistrado(String message) {
        super(message);  // Pasa el mensaje al constructor de RuntimeException
    }
}
