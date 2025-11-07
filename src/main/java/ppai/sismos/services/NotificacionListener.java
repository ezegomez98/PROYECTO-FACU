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

        // 1) Persistir registro(s) de notificación para el sistema de email (uno por destinatario)
        String dominio = ev.getDominioNotificacion();
        if (dominio != null && !dominio.trim().isEmpty()) {
            // Separar por comas y/o punto y coma
            String[] emails = dominio.split("[,;]");
            for (String e : emails) {
                String email = e.trim();
                if (email.isEmpty()) continue;
                Notificacion nEmail = Notificacion.builder()
                        .orden(ordenOpt.orElse(null))
                        .sistemaDestino("EMAIL")
                        .destinatario(email)
                        .estado("ENVIADO")
                        .intentos(1)
                        .fechaEnvio(ev.getFechaHora())
                        .build();
                notificacionRepository.save(nEmail);
            }
        }

        // 2) Persistir registros para cada monitor notificado
        List<String> monitores = gestor.obtenerMonitoresNotificados();
        for (String m : monitores) {
            Notificacion nm = Notificacion.builder()
                    .orden(ordenOpt.orElse(null))
                    .sistemaDestino("MONITOR")
                    .destinatario(m)
                    .estado("ENVIADO")
                    .intentos(1)
                    .fechaEnvio(ev.getFechaHora())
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
