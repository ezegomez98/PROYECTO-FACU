package ppai.sismos.boundary;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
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
    
    /**
     * Constructor por defecto
     */
    public InterfazEmail() {
        // Constructor vacío
    }
    
    /**
     * Factory method para crear una nueva instancia
     */
    public static InterfazEmail newInstance() {
        return new InterfazEmail();
    }
    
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
    
    /**
     * Método específico para enviar el email a los destinatarios
     */
    private void enviarEmail() {
        log.info("📨 ===== ENVIANDO EMAIL =====");
        log.info("De: sistema@redsismica.com");
        log.info("Asunto: Notificación de Cierre de Orden de Inspección");
        log.info("Cuerpo del mensaje:");
        log.info("─────────────────────────────────────────────────");
        log.info("Identificación del Sismógrafo: {}", identificacionSismografo);
        log.info("Estado: {}", nombreEstado);
        log.info("Fecha y Hora de Registro: {}", fechaYHoraRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        log.info("\nMotivos y Comentarios:");
        log.info("{}", motivosYComentarios);
        log.info("─────────────────────────────────────────────────");
        log.info("✅ Email enviado exitosamente");
        
        // Aquí iría la integración real con servicio de email (JavaMail, SendGrid, etc.)
        // Ejemplo: mailSender.send(construirMensaje());
    }
}
