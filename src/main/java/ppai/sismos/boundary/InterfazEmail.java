package ppai.sismos.boundary;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ppai.sismos.services.GestorCierreOI;
import ppai.sismos.observer.IObservadorCierreOI;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clase boundary InterfazEmail - Implementa IObservadorCierreOI
 * Responsable de enviar notificaciones por correo electrónico
 * cuando se cierra una Orden de Inspección.
 * 
 * Atributos según Observación 2 del CU:
 * - identificacionSismografo: identificador del sismógrafo
 * - nombreEstado: nombre del estado "Fuera de Servicio"
 * - fechaYHoraRegistro: fecha y hora del registro del nuevo estado
 * - motivosYComentarios: motivos y comentarios asociados al cambio
 */
@Component
@Slf4j
public class InterfazEmail implements IObservadorCierreOI {
    
    private String identificacionSismografo;
    private String nombreEstado;
    private LocalDateTime fechaYHoraRegistro;
    private String motivosYComentarios;

    @Autowired
    private ppai.sismos.repository.NotificacionRepository notificacionRepository;
    @Autowired
    private GestorCierreOI gestor;
    
    @Override
    public void enviarNotificacion(String identificacionSismografo, String nombreEstado, 
                                   LocalDateTime fechaYHoraRegistro, String motivosYComentarios) {
        // Guardar los datos recibidos del sujeto
        this.identificacionSismografo = identificacionSismografo;
        this.nombreEstado = nombreEstado;
        this.fechaYHoraRegistro = fechaYHoraRegistro;
        this.motivosYComentarios = motivosYComentarios;
        
        log.info("📧 Observador Email recibió notificación del cierre de OI");
        log.info("   Sismógrafo: {}", identificacionSismografo);
        log.info("   Estado: {}", nombreEstado);
        log.info("   Fecha/Hora: {}", fechaYHoraRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        
        // Invocar método de envío
        enviarEmail();
    }
    

    public static InterfazEmail newInstance() {
        return new InterfazEmail();
    }
        
    /**
     * Método específico para enviar el email a los destinatarios.
     */
    private void enviarEmail() {
        String mensaje = String.format(
            "Sismógrafo: %s\n" +
            "Estado: %s\n" +
            "Fecha y hora: %s\n" +
            "Motivos/Comentarios: %s",
            identificacionSismografo,
            nombreEstado,
            fechaYHoraRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
            motivosYComentarios
        );
        
        log.info("📨 ===== ENVIANDO EMAIL =====");
        log.info(mensaje);
        log.info("✅ Email enviado exitosamente");
        
        // Mostrar ventana emergente
        // Evitar deadlock: si ya estamos en el JavaFX Application Thread, llamar a showAndWait() directamente.
        // Obtener el dominio (lista de destinatarios). Podemos mostrar una ventana por cada email.
        // Usar método público del gestor para obtener los mails
        java.util.List<String> mailsResponsables = gestor.obtenerMailsResponsablesReparacion();

        if (mailsResponsables.isEmpty()) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
            alert.setTitle("Email NO enviado");
            alert.setHeaderText("No hay responsables registrados para recibir el correo");
            alert.setContentText(mensaje);
            log.info("No se envió email: no hay responsables registrados");
            alert.showAndWait();
            return;
        }

        // Mostrar una ventana por cada destinatario válido
        for (String to : mailsResponsables) {
            Runnable showAlert = () -> {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                alert.setTitle("Email Enviado");
                alert.setHeaderText("Correo enviado a " + to);
                alert.setContentText(mensaje);
                log.info("Mostrando ventana de notificación por email para {} (FX thread)...", to);
                alert.showAndWait();
            };

            if (javafx.application.Platform.isFxApplicationThread()) {
                showAlert.run();
            } else {
                java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
                javafx.application.Platform.runLater(() -> {
                    try {
                        showAlert.run();
                    } finally {
                        latch.countDown();
                    }
                });

                try {
                    latch.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("Error esperando ventana de email", e);
                }
            }
        }
    }
}
