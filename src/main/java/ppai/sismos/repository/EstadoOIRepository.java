package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.EstadoOI;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad EstadoOI.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface EstadoOIRepository extends JpaRepository<EstadoOI, Long> {
    
    /**
     * Busca un estado de orden por nombre.
     * @param nombre Nombre del estado
     * @return Optional con el estado si existe
     */
    Optional<EstadoOI> findByNombre(String nombre);
}
