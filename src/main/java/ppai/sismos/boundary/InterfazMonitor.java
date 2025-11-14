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
        @org.springframework.beans.factory.annotation.Autowired
        private ppai.sismos.services.GestorCierreOI gestor;
    @org.springframework.beans.factory.annotation.Autowired
    private ppai.sismos.repository.NotificacionRepository notificacionRepository;
    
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
        // Guardar los datos recibidos del sujeto (patrón observer)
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
     * Publica la notificación en todos los monitores CCRS obtenidos desde el gestor.
     */
    private void publicar() {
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

        java.util.List<String> monitores = gestor != null ? gestor.obtenerMonitoresCCRS() : java.util.Collections.singletonList("Monitor CCRS");
        if (monitores.isEmpty()) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
            alert.setTitle("Monitor NO disponible");
            alert.setHeaderText("No hay monitores CCRS registrados");
            alert.setContentText(mensaje);
            alert.showAndWait();
            return;
        }
        for (String monitor : monitores) {
            Runnable showAlert = () -> {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                alert.setTitle("Notificación CCRS");
                alert.setHeaderText("Notificación publicada en " + monitor);
                alert.setContentText(mensaje);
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
                }
            }
        }
    }
}
