package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.Sismografo;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad Sismografo.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface SismografoRepository extends JpaRepository<Sismografo, Long> {
    
    /**
     * Busca un sismógrafo por identificador.
     * @param identificadorSismografo Identificador único
     * @return Optional con el sismógrafo si existe
     */
    Optional<Sismografo> findByIdentificadorSismografo(String identificadorSismografo);
    
    /**
     * Busca sismógrafos por estación.
     * @param estacionId ID de la estación sismológica
     * @return Lista de sismógrafos
     */
    List<Sismografo> findByEstacionSismologicaId(Long estacionId);
    
    /**
     * Busca un sismógrafo por número de serie.
     * @param nroSerie Número de serie
     * @return Optional con el sismógrafo si existe
     */
    Optional<Sismografo> findByNroSerie(String nroSerie);
}
