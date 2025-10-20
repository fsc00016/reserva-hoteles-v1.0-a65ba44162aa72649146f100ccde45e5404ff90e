
package es.ujaen.dae.reservahoteles.entidades;

import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

/**
 *
 * @author ajrueda
 */
public class TestHotel {
    @Test
    void testReserva() {
        var hotel = new Hotel(1, "Gran Hotel Almería", "Almería", "Almería", "04001", 25, 50, 100, 180);
        var cliente = new Usuario("Pedro", "Jaén Jaén", "611203025", "pjaen@gmail.com", "miClAvE");

        var reserva1 = new Reserva(1, cliente, LocalDate.now().plusDays(15), LocalDate.now().plusDays(17), 0, 1);
        hotel.nuevaReserva(reserva1);

        var reserva2 = new Reserva(2, cliente, LocalDate.now().plusDays(30), LocalDate.now().plusDays(35), 1, 1);
        hotel.nuevaReserva(reserva2);
        
        // ARREGLAR PARA NO COMPARAR REFERENCIAS
        assertThat(hotel.reservasEntre(LocalDate.now().plusDays(10), LocalDate.now().plusDays(20))).containsExactly(reserva1);
        assertThat(hotel.reservasEntre(LocalDate.now().plusDays(25), LocalDate.now().plusDays(40))).containsExactly(reserva2);
    }
}
