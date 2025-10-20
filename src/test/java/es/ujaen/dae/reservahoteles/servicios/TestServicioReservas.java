
package es.ujaen.dae.reservahoteles.servicios;

import es.ujaen.dae.reservahoteles.entidades.Usuario;
import es.ujaen.dae.reservahoteles.entidades.Hotel;
import es.ujaen.dae.reservahoteles.excepciones.ClienteYaRegistrado;
import es.ujaen.dae.reservahoteles.excepciones.NoDisponibilidadReserva;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

/**
 * Test de integración del servicio principal del sistema
 * @author ajrueda
 */

@SpringBootTest(classes = es.ujaen.dae.reservahoteles.app.ReservaHoteles.class)
public class TestServicioReservas {
    
    @Autowired
    ServicioReservas servicio;
    
    @Test
    @DirtiesContext        
    void testNuevoClienteInvalido() {
        // Test con teléfono e email inválidos
        var cliente = new Usuario("Pedro", "Jaén Jaén", "611225", "pjaengmail.com", "miClAvE");
        
        assertThatThrownBy(() -> servicio.nuevoCliente(cliente)).isInstanceOf(ConstraintViolationException.class);

        // Test de intento de creación repetido
        var cliente2 = new Usuario("Pedro", "Jaén Jaén", "611301114", "pjaen@gmail.com", "miClAvE"); 
        servicio.nuevoCliente(cliente2);
        assertThatThrownBy(() -> servicio.nuevoCliente(cliente2)).isInstanceOf(ClienteYaRegistrado.class);        
    }   
    
    @Test
    @DirtiesContext        
    void testLoginCliente() {
        var cliente = new Usuario("Pedro", "Jaén Jaén", "611203025", "pjaen@gmail.com", "miClAvE");
        servicio.nuevoCliente(cliente);
        
        assertThat(servicio.login("ppp@gmail.com", "miClAvE")).isEmpty();
        assertThat(servicio.login("pjaen@gmail.com", "xyz")).isEmpty();
        assertThat(servicio.login("pjaen@gmail.com", "miClAvE")).hasValueSatisfying(c -> c.email().equals(cliente.email()));
    }
    
    @Test
    @DirtiesContext       
    void testBuscarHotel() {
        var hotel1 = new Hotel(1, "Gran Hotel Almería", "Almería", "Almería", "04001", 25, 50, 100, 180);
        var hotel2 = new Hotel(2, "Hotel Infanta Cristina", "Jaén", "Jaén", "23009", 30, 60, 120, 200);
        
        var direccion = servicio.login("direccion@hotelxyz.es", "SeCrEtO").get();
        
        servicio.nuevoHotel(direccion, hotel1);
        servicio.nuevoHotel(direccion, hotel2);
        
        List<Hotel> hoteles = servicio.buscarHotel("gran hotel", "  almeria");
   
        assertThat(hoteles).hasSize(1);
        assertThat(hoteles.get(0).id()).isEqualTo(1);
    }
    
    @Test
    @DirtiesContext       
    void testBuscarPorLocalidad() {
        var hotel1 = new Hotel(1, "Gran Hotel Almería", "Almería", "Almería", "04001", 25, 50, 100, 180);
        var hotel2 = new Hotel(2, "Hotel Espejo del Mar", "Almería", "Almería", "04001", 15, 35, 80, 110);
        var hotel3 = new Hotel(3, "Hotel Infanta Cristina", "Jaén", "Jaén", "23009", 30, 60, 120, 200);

        var direccion = servicio.login("direccion@hotelxyz.es", "SeCrEtO").get();
        
        servicio.nuevoHotel(direccion, hotel1);
        servicio.nuevoHotel(direccion, hotel2);
        servicio.nuevoHotel(direccion, hotel3);
                        
        List<Hotel> hoteles = servicio.buscarHotelesDisponiblesPorLocalidad("almeria", 
                LocalDate.now().plusDays(7), 
                LocalDate.now().plusDays(9), 
                0, 2);
   
        assertThat(hoteles).hasSize(2);
        assertThat(hoteles.get(0).id()).isEqualTo(1);
        assertThat(hoteles.get(1).id()).isEqualTo(2);
    }
    
    @Test
    @DirtiesContext       
    void testReservaHotel() {
        var direccion = servicio.login("direccion@hotelxyz.es", "SeCrEtO").get();
        servicio.nuevoHotel(direccion, new Hotel(1, "Bed and Breakfast Almería", "Almería", "Almería", "04001", 2, 2, 60, 100));
 
        servicio.nuevoCliente(new Usuario("Pedro", "Jaén Jaén", "611203025", "pjaen@gmail.com", "miClAvE"));
        
        var hotel = servicio.buscarHotel("bed and breakfast", "almeria").get(0);
        var cliente = servicio.login("pjaen@gmail.com", "miClAvE").get();
        
        var reserva = servicio.reserva(cliente, hotel, LocalDate.now().plusDays(7), LocalDate.now().plusDays(10), 0, 1);
        
        assertThat(reserva.fechaInicio()).isEqualTo(LocalDate.now().plusDays(7));
        assertThat(reserva.fechaFin()).isEqualTo(LocalDate.now().plusDays(10));
        assertThat(reserva.numHabDoble()).isEqualTo(1);
    }

    @Test
    @DirtiesContext       
    void testReservaHotelSinDisponibilidad() {
        var direccion = servicio.login("direccion@hotelxyz.es", "SeCrEtO").get();
        servicio.nuevoHotel(direccion, new Hotel(1, "Bed and Breakfast Almería", "Almería", "Almería", "04001", 2, 2, 60, 100));
 
        servicio.nuevoCliente(new Usuario("Pedro", "Jaén Jaén", "611203025", "pjaen@gmail.com", "miClAvE"));
        
        var hotel = servicio.buscarHotel("bed and breakfast", "almeria").get(0);
        var cliente = servicio.login("pjaen@gmail.com", "miClAvE").get();
        
        // Reservar 2 habitaciones dobles 
        servicio.reserva(cliente, hotel, LocalDate.now().plusDays(7), LocalDate.now().plusDays(10), 0, 2);

        // Reservar una simple y otra doble: no hay disponibilidad para fechas solapadas con la anterior reserva
        assertThatThrownBy(()-> servicio.reserva(cliente, hotel, LocalDate.now().plusDays(5), LocalDate.now().plusDays(8), 1, 2))
                .isInstanceOf(NoDisponibilidadReserva.class);
    }    
}
