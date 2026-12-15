package cr.ac.clinica.repository;

import cr.ac.clinica.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    java.util.List<Usuario> findByRolOrderByNombreAsc(cr.ac.clinica.model.Rol rol);
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
}
