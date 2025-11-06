package ppai.sismos.observer;

import java.time.LocalDateTime;

/**
 * Interfaz IObservadorCierreOI - Patrón Observer
 * Define el contrato para los observadores que reciben notificaciones
 * cuando se cierra una Orden de Inspección
 */
public interface IObservadorCierreOI {
    
    /**
     * Envía la notificación con los datos del cierre de OI
     * 
     * @param texto Contenido de la notificación (identificador sismógrafo, estado, motivos)
     * @param fechaYHora Fecha y hora del cambio de estado
     * @param dominio Destinatarios o ámbito de la notificación
     * @param formaNotificacion Formato de la notificación (Email, SMS, Monitor, etc.)
     */
    void enviarNotificacion(String texto, LocalDateTime fechaYHora, String dominio, String formaNotificacion);
}
