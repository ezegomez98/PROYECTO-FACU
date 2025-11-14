package ppai.sismos.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import ppai.sismos.events.NotificacionEvento;
import ppai.sismos.models.Notificacion;
import ppai.sismos.models.OrdenDeInspeccion;
import ppai.sismos.repository.NotificacionRepository;
import ppai.sismos.repository.OrdenDeInspeccionRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificacionListener {

    private final NotificacionRepository notificacionRepository;
    private final OrdenDeInspeccionRepository ordenRepository;
    private final GestorCierreOI gestor;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotificacion(NotificacionEvento ev) {
        log.info("[NotificacionListener] Evento recibido AFTER_COMMIT para orden {}", ev.getOrdenId());

        // Buscar la orden y asociarla a las notificaciones si existe
        Optional<OrdenDeInspeccion> ordenOpt = Optional.empty();
        if (ev.getOrdenId() != null) {
            ordenOpt = ordenRepository.findById(ev.getOrdenId());
        }


        // Persistir notificaciones solo con los campos requeridos
        String identificacionSismografo = gestor.getIdentificacionSismografo();
        String estado = gestor.getNombreEstado();
        LocalDateTime fechaHora = gestor.getFechaYHoraRegistro();
        String motivosYComentarios = gestor.getMotivosYComentarios();

        // Email notifications
        String dominio = ev.getDominioNotificacion();
        if (dominio != null && !dominio.trim().isEmpty()) {
            String[] emails = dominio.split("[,;]");
            for (String email : emails) {
                email = email.trim();
                if (email.isEmpty()) continue;
                Notificacion nEmail = Notificacion.builder()
                        .identificacionSismografo(identificacionSismografo)
                        .estado(estado)
                        .fechaHora(fechaHora)
                        .motivosYComentarios(motivosYComentarios)
                        .build();
                notificacionRepository.save(nEmail);
            }
        }

        // Monitor notifications
        List<String> monitores = gestor.obtenerMonitoresNotificados();
        for (String monitor : monitores) {
            Notificacion nm = Notificacion.builder()
                    .identificacionSismografo(identificacionSismografo)
                    .estado(estado)
                    .fechaHora(fechaHora)
                    .motivosYComentarios(motivosYComentarios)
                    .build();
            notificacionRepository.save(nm);
        }

        // 3) Invocar la notificación a los observadores (muestra popups/monitores)
        try {
            gestor.notificar();
        } catch (Exception e) {
            log.error("Error al notificar observadores: {}", e.getMessage(), e);
        }
    }
}
