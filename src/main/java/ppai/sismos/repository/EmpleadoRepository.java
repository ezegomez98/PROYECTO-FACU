package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.Empleado;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad Empleado.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    
    /**
     * Busca empleados por rol.
     * @param rolId ID del rol
     * @return Lista de empleados con ese rol
     */
    List<Empleado> findByRolId(Long rolId);
    
    /**
     * Busca un empleado por mail.
     * @param mail Mail del empleado
     * @return Optional con el empleado si existe
     */
    Optional<Empleado> findByMail(String mail);
    
    /**
     * Busca empleados por nombre y apellido.
     * @param nombre Nombre del empleado
     * @param apellido Apellido del empleado
     * @return Lista de empleados que coinciden
     */
    List<Empleado> findByNombreAndApellido(String nombre, String apellido);
    
    /**
     * Busca todos los empleados con un rol específico por nombre de rol.
     * @param rolNombre Nombre del rol
     * @return Lista de empleados con ese rol
     */
    @Query("SELECT e FROM Empleado e JOIN FETCH e.rol r WHERE r.nombre = :rolNombre")
    List<Empleado> findByRolNombre(@Param("rolNombre") String rolNombre);
}
