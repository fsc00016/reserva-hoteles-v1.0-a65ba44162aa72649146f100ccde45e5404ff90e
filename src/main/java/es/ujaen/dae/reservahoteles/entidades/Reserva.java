
package es.ujaen.dae.reservahoteles.entidades;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

/**
 *
 * @author ajrueda
 */
public class Reserva {
    // clave
    @Positive
    int num;
    
    // Fechas de inicio y fin de reserva
    LocalDate fechaInicio;
    LocalDate fechaFin;
    
    // Número de habitaciones reservadas;
    @PositiveOrZero
    int numHabSimple;
    @PositiveOrZero
    int numHabDoble;
    
    @NotNull
    Usuario cliente;

    public Reserva(int num, Usuario cliente, LocalDate fechaInicio, LocalDate fechaFin, int numHabSimple, int numHabDoble) {
        this.num = num;
        this.cliente = cliente;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.numHabSimple = numHabSimple;
        this.numHabDoble = numHabDoble;
    }
    
    public LocalDate fechaInicio() {
        return fechaInicio;
    }
    
    public LocalDate fechaFin() {
        return fechaFin;
    }
    
    public int numHabSimple() {
        return numHabSimple;
    }
    
    public int numHabDoble() {
        return numHabDoble;
    }
    
    public Usuario cliente() {
        return cliente;
    }
    
    /**
     * Implementa la precondición para que una reserva sea válida:
     * fecha de fin de reserva posterior a la de inicio y número de habitaciones
     * distinto de cero.
     * 
     * @return true si la reserva es válida; false en caso contrario
     */
    public boolean valida() {
        return fechaInicio.isBefore(fechaFin) && numHabSimple + numHabDoble > 0;
    }
}
