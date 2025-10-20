package es.ujaen.dae.reservahoteles.excepciones;

public class IncidenciaNoEncontrada extends RuntimeException {
    public IncidenciaNoEncontrada(String mensaje) {
        super(mensaje);
    }
}