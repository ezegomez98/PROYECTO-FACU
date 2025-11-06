package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.Usuario;

/**
 * Repositorio JPA para la entidad Usuario.
 * Proporciona operaciones CRUD básicas.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
