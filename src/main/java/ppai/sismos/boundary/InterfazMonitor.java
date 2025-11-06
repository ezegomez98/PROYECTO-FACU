package ppai.sismos.boundary;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ppai.sismos.observer.IObservadorCierreOI;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clase boundary InterfazMonitor - Implementa IObservadorCierreOI
 * Responsable de publicar notificaciones en los monitores del CCRS
 * (Centro de Control de Red Sísmica) cuando se cierra una Orden de Inspección.
 * 
 * Atributos según Observación 2 del CU:
 * - identificacionSismografo: identificador del sismógrafo
 * - nombreEstado: nombre del estado "Fuera de Servicio"
 * - fechaYHoraRegistro: fecha y hora del registro del nuevo estado
 * - motivosYComentarios: motivos y comentarios asociados al cambio
 */
@Component
@Slf4j
public class InterfazMonitor implements IObservadorCierreOI {
    
    private String identificacionSismografo;
    private String nombreEstado;
    private LocalDateTime fechaYHoraRegistro;
    private String motivosYComentarios;
    
    /**
     * Constructor por defecto
     */
    public InterfazMonitor() {
        // Constructor vacío
    }
    
    /**
     * Factory method para crear una nueva instancia
     */
    public static InterfazMonitor newInstance() {
        return new InterfazMonitor();
    }
    
    @Override
    public void enviarNotificacion(String identificacionSismografo, String nombreEstado, 
                                   LocalDateTime fechaYHoraRegistro, String motivosYComentarios) {
        // Guardar los datos recibidos del sujeto
        this.identificacionSismografo = identificacionSismografo;
        this.nombreEstado = nombreEstado;
        this.fechaYHoraRegistro = fechaYHoraRegistro;
        this.motivosYComentarios = motivosYComentarios;
        
        log.info("📺 Observador Monitor recibió notificación del cierre de OI");
        log.info("   Sismógrafo: {}", identificacionSismografo);
        log.info("   Estado: {}", nombreEstado);
        log.info("   Fecha/Hora: {}", fechaYHoraRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        
        // Invocar método de publicación
        publicar();
    }
    
    /**
     * Método específico para publicar en los monitores del CCRS
     */
    private void publicar() {
        log.info("🖥️  ===== PUBLICANDO EN MONITORES CCRS =====");
        log.info("Tipo: Notificación de Cierre de Orden de Inspección");
        log.info("─────────────────────────────────────────────────");
        log.info("Identificación del Sismógrafo: {}", identificacionSismografo);
        log.info("Estado: {}", nombreEstado);
        log.info("Fecha y Hora de Registro: {}", fechaYHoraRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        log.info("\nMotivos y Comentarios:");
        log.info("{}", motivosYComentarios);
        log.info("─────────────────────────────────────────────────");
        log.info("✅ Notificación publicada en monitores exitosamente");
        
        // Aquí iría la integración real con sistema de monitores (WebSocket, Server-Sent Events, etc.)
        // Ejemplo: monitorService.broadcast(construirMensaje());
    }
}
