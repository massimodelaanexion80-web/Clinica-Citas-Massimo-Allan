package cr.ac.clinica.config;

import cr.ac.clinica.model.Rol;
import cr.ac.clinica.model.Usuario;
import cr.ac.clinica.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdministradorInicial {
    // Un administrador solo se crea si el docente o el equipo configura las variables.
    // Nunca publicamos una contraseña predeterminada en el repositorio.
    @Bean
    CommandLineRunner cargarAdministrador(UsuarioRepository usuarios, PasswordEncoder encoder,
        @Value("${clinica.admin.correo:}") String correo,
        @Value("${clinica.admin.contrasena:}") String contrasena) {
        return args -> {
            if (correo == null || correo.isBlank() || contrasena == null || contrasena.isBlank()) return;
            if (contrasena.length() < 8) throw new IllegalArgumentException("Contraseña admin: mínimo 8 caracteres");
            String normalizado = correo.trim().toLowerCase();
            if (!usuarios.existsByCorreo(normalizado)) {
                usuarios.save(new Usuario("Administrador", normalizado, encoder.encode(contrasena), Rol.ADMIN));
            }
        };
    }
}
