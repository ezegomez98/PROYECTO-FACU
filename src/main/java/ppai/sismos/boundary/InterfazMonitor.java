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
    public void enviarNotificacion(String texto, LocalDateTime fechaYHora, String dominio, String formaNotificacion) {
        // Parsear el texto para extraer los datos según Observación 2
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
        
        log.info("📺 Preparando publicación en monitores...");
        log.info("   Destino: Monitores CCRS");
        log.info("   Fecha/Hora: {}", fechaYHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        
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
