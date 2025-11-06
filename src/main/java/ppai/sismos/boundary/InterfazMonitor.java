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
    
    private static int contadorMonitores = 0;
    private final int numeroMonitor;
    
    private String identificacionSismografo;
    private String nombreEstado;
    private LocalDateTime fechaYHoraRegistro;
    private String motivosYComentarios;
    
    /**
     * Constructor que asigna un número de monitor único (como en C# con el parámetro i)
     */
    public InterfazMonitor() {
        this.numeroMonitor = ++contadorMonitores;
    }
    
    /**
     * Factory method para crear una nueva instancia con número de monitor
     */
    public static InterfazMonitor newInstance() {
        return new InterfazMonitor();
    }

    /**
     * Devuelve el número asignado a este monitor (para mostrar en listados)
     */
    public int getNumeroMonitor() {
        return numeroMonitor;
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
     * Método específico para publicar en los monitores del CCRS.
     * Equivalente a publicar() en C# que muestra un MessageBox.
     * 
     * En C#:
     * MessageBox.Show($"MONITOR {nroMonitor}\n" +
     *                 $"Sismógrafo: {identificadorSismografo}\n" +
     *                 $"Estado: {nombreEstadoSismografoFueraServicio}\n" +
     *                 $"Fecha y hora: {fechaHoraActual}\n");
     */
    private void publicar() {
        String mensaje = String.format(
            "Sismógrafo: %s\n" +
            "Estado: %s\n" +
            "Fecha y hora: %s",
            identificacionSismografo,
            nombreEstado,
            fechaYHoraRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
        );
        
        log.info("🖥️  ===== PUBLICANDO EN MONITOR {} =====", numeroMonitor);
        log.info(mensaje);
        log.info("✅ Notificación publicada en monitor {} exitosamente", numeroMonitor);
        
        // Mostrar ventana emergente (equivalente a MessageBox.Show en C#)
        // Evitar deadlock: si ya estamos en el JavaFX Application Thread, llamar a showAndWait() directamente.
        if (javafx.application.Platform.isFxApplicationThread()) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("Monitor Actualizado");
            alert.setHeaderText("MONITOR " + numeroMonitor);
            alert.setContentText(mensaje);
            log.info("Mostrando ventana de notificación del monitor {} (FX thread)...", numeroMonitor);
            alert.showAndWait();
        } else {
            java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            javafx.application.Platform.runLater(() -> {
                try {
                    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                    alert.setTitle("Monitor Actualizado");
                    alert.setHeaderText("MONITOR " + numeroMonitor);
                    alert.setContentText(mensaje);
                    log.info("Mostrando ventana de notificación del monitor {}...", numeroMonitor);
                    alert.showAndWait();
                } finally {
                    latch.countDown();
                }
            });

            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Error esperando ventana del monitor {}", numeroMonitor, e);
            }
        }
    }
}
