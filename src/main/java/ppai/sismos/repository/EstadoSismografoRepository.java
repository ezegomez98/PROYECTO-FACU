package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ppai.sismos.models.EstadoSismografo;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad EstadoSismografo.
 * Proporciona operaciones CRUD básicas y consultas personalizadas.
 */
@Repository
public interface EstadoSismografoRepository extends JpaRepository<EstadoSismografo, Long> {
    
    /**
     * Busca un estado de sismógrafo por nombre.
     * @param nombre Nombre del estado
     * @return Optional con el estado si existe
     */
    Optional<EstadoSismografo> findByNombre(String nombre);
}
