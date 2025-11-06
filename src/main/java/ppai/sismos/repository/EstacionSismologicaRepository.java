package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.EstacionSismologica;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad EstacionSismologica.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface EstacionSismologicaRepository extends JpaRepository<EstacionSismologica, Long> {
    
    /**
     * Busca una estación por código.
     * @param codigoEstacion Código de la estación
     * @return Optional con la estación si existe
     */
    Optional<EstacionSismologica> findByCodigoEstacion(Integer codigoEstacion);
    
    /**
     * Busca una estación por nombre.
     * @param nombre Nombre de la estación
     * @return Optional con la estación si existe
     */
    Optional<EstacionSismologica> findByNombre(String nombre);
}
