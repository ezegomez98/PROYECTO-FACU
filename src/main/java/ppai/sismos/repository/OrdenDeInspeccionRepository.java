package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.OrdenDeInspeccion;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad OrdenDeInspeccion.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface OrdenDeInspeccionRepository extends JpaRepository<OrdenDeInspeccion, Long> {
    
    /**
     * Busca una orden por número.
     * @param numeroOrden Número de orden
     * @return Optional con la orden si existe
     */
    Optional<OrdenDeInspeccion> findByNumeroOrden(Integer numeroOrden);
    
    /**
     * Busca órdenes por empleado con todas las relaciones cargadas (eager).
     * @param empleadoId ID del empleado
     * @return Lista de órdenes con empleado, estado y estación cargados
     */
    @Query("SELECT o FROM OrdenDeInspeccion o " +
           "LEFT JOIN FETCH o.empleado e " +
           "LEFT JOIN FETCH e.rol " +
           "LEFT JOIN FETCH o.estadoOI " +
           "LEFT JOIN FETCH o.estacionSismologica " +
           "WHERE o.empleado.id = :empleadoId")
    List<OrdenDeInspeccion> findByEmpleadoId(@Param("empleadoId") Long empleadoId);
    
    /**
     * Busca órdenes por empleado y estado.
     * @param empleadoId ID del empleado
     * @param estadoOIId ID del estado
     * @return Lista de órdenes
     */
    @Query("SELECT o FROM OrdenDeInspeccion o WHERE o.empleado.id = :empleadoId AND o.estadoOI.id = :estadoOIId")
    List<OrdenDeInspeccion> findByEmpleadoAndEstado(@Param("empleadoId") Long empleadoId, 
                                                     @Param("estadoOIId") Long estadoOIId);
    
    /**
     * Busca órdenes por estación sismológica.
     * @param estacionId ID de la estación
     * @return Lista de órdenes
     */
    List<OrdenDeInspeccion> findByEstacionSismologicaId(Long estacionId);
}
