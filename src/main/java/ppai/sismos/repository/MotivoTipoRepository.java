package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.MotivoTipo;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad MotivoTipo.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface MotivoTipoRepository extends JpaRepository<MotivoTipo, Long> {
    
    /**
     * Busca un tipo de motivo por descripción.
     * @param descripcion Descripción del tipo de motivo
     * @return Optional con el tipo si existe
     */
    Optional<MotivoTipo> findByDescripcion(String descripcion);
    
    /**
     * Busca tipos de motivo por lista de descripciones.
     * @param descripciones Lista de descripciones
     * @return Lista de tipos de motivo
     */
    List<MotivoTipo> findByDescripcionIn(List<String> descripciones);
}
