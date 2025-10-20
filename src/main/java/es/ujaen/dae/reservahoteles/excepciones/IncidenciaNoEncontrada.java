package es.ujaen.dae.reservahoteles.excepciones;
/**
 *
 * @author fsc00016@red.ujaen.es
 */
public class IncidenciaNoEncontrada extends RuntimeException {
    public IncidenciaNoEncontrada(String mensaje) {
        super(mensaje);
    }
}