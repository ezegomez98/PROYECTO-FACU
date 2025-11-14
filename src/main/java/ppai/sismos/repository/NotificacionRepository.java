package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ppai.sismos.models.Notificacion;


public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
	// Eliminar método que ya no corresponde a la entidad actual
}
