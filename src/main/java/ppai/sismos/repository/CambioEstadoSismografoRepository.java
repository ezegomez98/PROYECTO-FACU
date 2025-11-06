package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.CambioEstadoSismografo;

import java.util.List;

/**
 * Repositorio JPA para la entidad CambioEstadoSismografo.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface CambioEstadoSismografoRepository extends JpaRepository<CambioEstadoSismografo, Long> {
    
    /**
     * Busca cambios de estado por sismógrafo.
     * @param sismografoId ID del sismógrafo
     * @return Lista de cambios de estado
     */
    List<CambioEstadoSismografo> findBySismografoId(Long sismografoId);
    
    /**
     * Busca cambios de estado por empleado responsable.
     * @param responsableId ID del empleado responsable
     * @return Lista de cambios de estado
     */
    List<CambioEstadoSismografo> findByResponsableInspeccionId(Long responsableId);
}
