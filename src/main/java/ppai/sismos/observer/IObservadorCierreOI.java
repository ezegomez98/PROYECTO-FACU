package ppai.sismos.observer;

import java.time.LocalDateTime;

/**
 * Interfaz IObservadorCierreOI - Patrón Observer
 * Define el contrato para los observadores que reciben notificaciones
 * cuando se cierra una Orden de Inspección.
 * 
 * Según Observación 2, los observadores deben recibir:
 * - identificacionSismografo
 * - nombreEstado
 * - fechaYHoraRegistro
 * - motivosYComentarios
 */
public interface IObservadorCierreOI {
    
    /**
     * Envía la notificación con los datos del cierre de OI (Observación 2)
     * 
     * @param identificacionSismografo Identificador del sismógrafo
     * @param nombreEstado Nombre del estado ("Fuera de Servicio")
     * @param fechaYHoraRegistro Fecha y hora del cambio de estado
     * @param motivosYComentarios Motivos y comentarios del cambio
     */
    void enviarNotificacion(String identificacionSismografo, String nombreEstado, 
                           LocalDateTime fechaYHoraRegistro, String motivosYComentarios);
}
