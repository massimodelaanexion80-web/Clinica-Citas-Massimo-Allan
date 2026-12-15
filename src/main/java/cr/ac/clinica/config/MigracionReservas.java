package cr.ac.clinica.config;

import cr.ac.clinica.service.ServicioCitas;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MigracionReservas {
    @Bean
    ApplicationRunner migrarReservas(ServicioCitas servicio) {
        return args -> servicio.normalizarReservasAnteriores();
    }
}
