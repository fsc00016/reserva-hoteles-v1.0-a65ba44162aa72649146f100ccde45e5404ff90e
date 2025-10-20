
package es.ujaen.dae.reservahoteles.entidades;

import es.ujaen.dae.reservahoteles.excepciones.ReservaNoValida;
import es.ujaen.dae.reservahoteles.excepciones.NoDisponibilidadReserva;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 *
 * @author ajrueda
 */
public class Hotel {
    @Positive
    int id;
    @NotBlank
    String nombre;
    
    // Dirección
    @NotBlank
    String localidad;
    @NotBlank
    String provincia;
    @Pattern(regexp="^(?:0[1-9]|[1-4]\\d|5[0-2])\\d{3}$", message = "No es un código postal válido")
    String cp;
    
    // Disponibilidad habitaciones
    @PositiveOrZero
    int numHabSimple;
    @PositiveOrZero
    int numHabDoble;
    
    // Precio habitaciones
    @PositiveOrZero
    int precioHabSimple;
    @PositiveOrZero
    int precioHabDoble;
    
    List<Reserva> reservas;

    public Hotel(int id, String nombre, String localidad, String provincia, String cp, int numHabSimple, int numHabDoble, int precioHabSimple, int precioHabDoble) {
        this.id = id;
        this.nombre = nombre;
        this.localidad = localidad;
        this.provincia = provincia;
        this.cp = cp;
        this.numHabSimple = numHabSimple;
        this.numHabDoble = numHabDoble;
        this.precioHabSimple = precioHabSimple;
        this.precioHabDoble = precioHabDoble;
        
        reservas = new LinkedList<>();
    }

    /**
     * Realza una reserva en el hotel
     * @param reserva la reserva a añadir
     */
    public void nuevaReserva(Reserva reserva) {
        if (!reserva.valida())
            throw new ReservaNoValida();
        
        if (!disponible(reserva.fechaInicio(), reserva.fechaFin(), reserva.numHabSimple(), reserva.numHabDoble()))
            throw new NoDisponibilidadReserva();

        reservas.add(reserva);
    }
    
    /**
     * Comprueba si hay disponibilidad en las fechas indicadas
     * @param fechaInicio fecha de inicio de la reserva
     * @param fechaFin fecha de final de la reserva
     * @param numHabSimple número de habitaciones simples solicitadas
     * @param numHabDoble número de habitaciones dobles solicitadas
     * @return true si hay disponibilidad, false en caso contrario
     */
    public boolean disponible(LocalDate fechaInicio, LocalDate fechaFin, int numHabSimple, int numHabDoble) {
        for (var fecha = fechaInicio.plusDays(0); fecha.isBefore(fechaFin); fecha = fecha.plusDays(1))
            if (!disponible(fecha, numHabSimple, numHabDoble))
                return false;
  
        return true;
    }
    
    /**
     * Comprueba si hay disponibilidad en un día concreto
     * @param fecha día a comprobar
     * @param numHabSimple número de habitaciones simples solicitadas
     * @param numHabDoble número de habitaciones dobles solicitadas
     * @return true si hay disponibilidad, false en caso contrario
     */
    public boolean disponible(LocalDate fecha, int numHabSimple, int numHabDoble) {
        int numHabSimpleDisponibles = numHabSimple;
        int numHabDobleDisponibles = numHabDoble;
        
        for (var reserva: reservas) {
            if (fechaEnIntervalo(fecha, reserva.fechaInicio(), reserva.fechaFin())) {
                numHabSimpleDisponibles -= reserva.numHabSimple();
                numHabDobleDisponibles -= reserva.numHabDoble();
            }
        }
        
        return numHabSimpleDisponibles >= numHabSimple && numHabDobleDisponibles >= numHabDoble;
    }
    
    /**
     * Devolver las reservas que solapan el intervalo dado
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha fin
     * @return la lista de reservas
     */
    public List<Reserva> reservasEntre(LocalDate fechaInicio, LocalDate fechaFin) {
        return reservas.stream().filter(r -> r.fechaInicio().isBefore(fechaFin) 
                && r.fechaFin().isAfter(fechaInicio)).toList();
    }
    
    public int id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }
    
    public String localidad() {
        return localidad;
    }

    public void nombre(String nombre) {
        this.nombre = nombre;
    }

    public int numHabSimple() {
        return numHabSimple;
    }

    public int numHabDoble() {
        return numHabDoble;
    }

    public int precioHabSimple() {
        return precioHabSimple;
    }

    public int precioHabDoble() {
        return precioHabDoble;
    }

    public String provincia() {
        return provincia;
    }

    public String cp() {
        return cp;
    }
   
    /**
     * Operación auxiliar para comprobar si una fecha están dentro de un intervalo dado
     * (incluyendo extremos)
     * @param fecha la fecha a comprobar
     * @param fechaInicio la fecha de inicio del intervalo
     * @param fechaFin la fecha de fin del intervalo
     * @return true si la fecha está en el intervalo dado, false en caso contrario
     */
    private static boolean fechaEnIntervalo(LocalDate fecha, LocalDate fechaInicio, LocalDate fechaFin) {
        return fecha.isAfter(fechaInicio.minusDays(1)) && fecha.isBefore(fechaFin.plusDays(1));
    } 

    /**
     * Elimina las reservas anteriores a una fecha limite
     * @param fechaLimite la fecha límite para preservar una reserva
     */
    public void eliminarReservasAnteriores(LocalDate fechaLimite) {
        var i = reservas.iterator();
        while (i.hasNext()) {
            Reserva reserva = i.next();
            if (reserva.fechaFin().isBefore(fechaLimite))
                i.remove();
        }
    }
}
