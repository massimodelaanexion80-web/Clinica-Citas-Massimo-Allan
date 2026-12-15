package cr.ac.clinica.config;

import cr.ac.clinica.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ConfiguracionSeguridad {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    Clock clock() { return Clock.system(ZoneId.of("America/Costa_Rica")); }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return correo -> usuarios.findByCorreo(correo.trim().toLowerCase())
            .map(usuario -> User.withUsername(usuario.getCorreo())
                .password(usuario.getContrasenaHash())
                .roles(usuario.getRol().name())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("No existe ese usuario"));
    }

    // Solo API: autenticación Basic sin sesión, para probar en Postman.
    // En un despliegue real se usa HTTPS y se revisa un mecanismo de tokens.
    @Bean
    @Order(1)
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/v1/**")
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/api/v1/citas", "/api/v1/citas/**").hasRole("PACIENTE")
                .anyRequest().denyAll())
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(AbstractHttpConfigurer::disable)
            .httpBasic(Customizer.withDefaults())
            .formLogin(AbstractHttpConfigurer::disable);
        return http.build();
    }

    // Sitio web: conserva las sesiones, roles y la protección CSRF.
    @Bean
    @Order(2)
    SecurityFilterChain webSecurity(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(reglas -> reglas
            .requestMatchers("/", "/registro", "/login", "/css/**", "/error").permitAll()
            .requestMatchers("/paciente/**").hasRole("PACIENTE")
            .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login")
                .successHandler((req, resp, auth) -> {
                    boolean admin = auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                    resp.sendRedirect(admin ? "/admin/citas" : "/paciente/citas");
                }).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }
}
