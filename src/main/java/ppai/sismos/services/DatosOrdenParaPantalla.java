package ppai.sismos.services;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ppai.sismos.models.OrdenDeInspeccion;
import ppai.sismos.models.Sismografo;

import java.time.LocalDateTime;

/**
 * Clase auxiliar para representar datos de orden para mostrar en pantalla.
 * Migrado desde C# tuple (int NumeroOrden, DateTime FechaFinalizacion, string NombreEstacion, int IdentificadorSismografo)
 * + referencias a objetos de dominio.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DatosOrdenParaPantalla {
    private Integer numeroOrden;
    private LocalDateTime fechaFinalizacion;
    private String nombreEstacion;
    private String identificadorSismografo;
    
    // Referencias a objetos de dominio (no mostrados en pantalla pero necesarios para operaciones)
    private OrdenDeInspeccion orden;
    private Sismografo sismografo;
    
    /**
     * Constructor para pantalla (solo datos visuales).
     */
    public DatosOrdenParaPantalla(Integer numeroOrden, LocalDateTime fechaFinalizacion, 
                                   String nombreEstacion, String identificadorSismografo) {
        this.numeroOrden = numeroOrden;
        this.fechaFinalizacion = fechaFinalizacion;
        this.nombreEstacion = nombreEstacion;
        this.identificadorSismografo = identificadorSismografo;
    }
}
