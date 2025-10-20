package es.ujaen.dae.reservahoteles.excepciones;
/**
 *
 * @author fsc00016@red.ujaen.es
 */
public class NoAutorizadoException extends RuntimeException {
    public NoAutorizadoException(String mensaje) {
        super(mensaje);
    }
}