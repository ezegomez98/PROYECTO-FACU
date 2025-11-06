package ppai.sismos.observer;

/**
 * Interfaz ISujeto - Patrón Observer
 * Define el contrato para los sujetos que notifican a observadores
 */
public interface ISujeto {
    
    /**
     * Notifica a todos los observadores suscritos
     */
    void notificar();
    
    /**
     * Suscribe un observador para recibir notificaciones
     * @param observador El observador a suscribir
     */
    void suscribir(IObservadorCierreOI observador);
    
    /**
     * Quita un observador de la lista de suscritos
     * @param observador El observador a quitar
     */
    void quitar(IObservadorCierreOI observador);
}
