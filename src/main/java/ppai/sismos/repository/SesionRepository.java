package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.Sesion;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad Sesion.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface SesionRepository extends JpaRepository<Sesion, Long> {
    
    /**
     * Busca la sesión activa más reciente (sin fecha fin) con todas las relaciones cargadas.
     * Carga eagerly: Sesion -> Usuario -> Empleado -> Rol
     * @return Optional con la sesión activa si existe
     */
    @Query("SELECT s FROM Sesion s " +
           "LEFT JOIN FETCH s.usuarioLogueado u " +
           "LEFT JOIN FETCH u.empleado e " +
           "LEFT JOIN FETCH e.rol " +
           "WHERE s.fechaFin IS NULL " +
           "ORDER BY s.fechaInicio DESC")
    Optional<Sesion> findSesionActiva();
    
    /**
     * Busca sesiones por usuario.
     * @param usuarioId ID del usuario
     * @return Lista de sesiones del usuario
     */
    java.util.List<Sesion> findByUsuarioLogueadoId(Long usuarioId);
}
