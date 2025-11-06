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
    public void enviarNotificacion(String texto, LocalDateTime fechaYHora, String dominio, String formaNotificacion) {
        // Parsear el texto para extraer los datos según Observación 2
        // El texto viene en formato:
        // "Identificación del Sismógrafo: XXX\nEstado: Fuera de Servicio\nFecha...\n\nMotivos:\n1. ..."
        
        String[] lineas = texto.split("\n");
        
        // Extraer identificación del sismógrafo (primera línea)
        if (lineas.length > 0 && lineas[0].startsWith("Identificación del Sismógrafo:")) {
            this.identificacionSismografo = lineas[0].substring("Identificación del Sismógrafo:".length()).trim();
        }
        
        // Extraer nombre del estado (segunda línea)
        if (lineas.length > 1 && lineas[1].startsWith("Estado:")) {
            this.nombreEstado = lineas[1].substring("Estado:".length()).trim();
        }
        
        // Fecha y hora de registro
        this.fechaYHoraRegistro = fechaYHora;
        
        // Extraer motivos y comentarios (todo después de "Motivos:")
        StringBuilder motivos = new StringBuilder();
        boolean capturandoMotivos = false;
        for (String linea : lineas) {
            if (linea.startsWith("Motivos:")) {
                capturandoMotivos = true;
                continue;
            }
            if (capturandoMotivos && !linea.trim().isEmpty()) {
                motivos.append(linea).append("\n");
            }
        }
        this.motivosYComentarios = motivos.toString().trim();
        
        log.info("📧 Preparando notificación por Email...");
        log.info("   Destinatarios: {}", dominio);
        log.info("   Fecha/Hora: {}", fechaYHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        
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
