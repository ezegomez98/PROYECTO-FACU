package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.MotivoFueraServicio;

import java.util.List;

/**
 * Repositorio JPA para la entidad MotivoFueraServicio.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface MotivoFueraServicioRepository extends JpaRepository<MotivoFueraServicio, Long> {
    
    /**
     * Busca motivos por cambio de estado.
     * @param cambioEstadoId ID del cambio de estado
     * @return Lista de motivos
     */
    List<MotivoFueraServicio> findByCambioEstadoSismografoId(Long cambioEstadoId);
    
    /**
     * Busca motivos por tipo.
     * @param motivoTipoId ID del tipo de motivo
     * @return Lista de motivos
     */
    List<MotivoFueraServicio> findByMotivoTipoId(Long motivoTipoId);
}
