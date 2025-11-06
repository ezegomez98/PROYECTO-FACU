package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad EstacionSismologica - Representa las estaciones sismológicas
 * donde se instalan los sismógrafos.
 * Migrado desde C# PPAISismos.Entidades.EstacionSismologica
 */
@Entity
@Table(name = "estaciones_sismologicas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstacionSismologica {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "codigo_estacion", unique = true)
    private Integer codigoEstacion;
    
    @Column(nullable = false)
    private String nombre;
    
    private Double latitud;
    
    private Double longitud;
    
    @Column(name = "nro_certificacion_adquisicion")
    private String nroCertificacionAdquisicion;
    
    @Column(name = "documento_certificacion_adquirido")
    private String documentoCertificacionAdquirido;
    
    // Método de negocio migrado de C#
    public String getNombre() {
        return nombre;
    }
}
