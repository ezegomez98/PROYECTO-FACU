package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.Usuario;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad Usuario.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    /**
     * Busca un usuario por nombre de usuario.
     * @param nombreUsuario Nombre de usuario
     * @return Optional con el usuario si existe
     */
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);
    
    /**
     * Verifica si existe un usuario con el nombre especificado.
     * @param nombreUsuario Nombre de usuario
     * @return true si existe, false en caso contrario
     */
    boolean existsByNombreUsuario(String nombreUsuario);
    
    /**
     * Busca un usuario por empleado.
     * @param empleadoId ID del empleado
     * @return Optional con el usuario si existe
     */
    Optional<Usuario> findByEmpleadoId(Long empleadoId);
}
