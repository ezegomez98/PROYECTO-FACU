package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad MotivoFueraServicio - Representa un motivo específico
 * por el cual un sismógrafo quedó fuera de servicio.
 * Migrado desde C# PPAISismos.Entidades.MotivoFueraServicio
 */
@Entity
@Table(name = "motivos_fuera_servicio")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MotivoFueraServicio {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT")
    private String comentario;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "motivo_tipo_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private MotivoTipo motivoTipo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cambio_estado_sismografo_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private CambioEstadoSismografo cambioEstadoSismografo;
}
