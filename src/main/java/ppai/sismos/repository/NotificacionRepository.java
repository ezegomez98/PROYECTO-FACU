package ppai.sismos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ppai.sismos.models.Notificacion;

import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
	List<Notificacion> findByOrden_Id(Long ordenId);
}
