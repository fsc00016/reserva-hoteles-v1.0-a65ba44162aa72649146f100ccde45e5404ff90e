
package es.ujaen.dae.reservahoteles.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 *
 * @author ajrueda
 */
@SpringBootApplication(scanBasePackages="es.ujaen.dae.reservahoteles.servicios")
@EnableScheduling
public class ReservaHoteles {    
    public static void main(String[] args) {
        SpringApplication.run(ReservaHoteles.class);
    }
}
