package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad CambioEstadoSismografo - Representa un cambio de estado
 * en el historial de un sismógrafo.
 * Migrado desde C# PPAISismos.Entidades.CambioEstadoSismografo
 */
@Entity
@Table(name = "cambios_estado_sismografo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CambioEstadoSismografo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "fecha_hora_inicio", nullable = false)
    private LocalDateTime fechaHoraInicio;
    
    @Column(name = "fecha_hora_fin")
    private LocalDateTime fechaHoraFin;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado_sismografo_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EstadoSismografo estadoSismografo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_inspeccion_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empleado responsableInspeccion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sismografo_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Sismografo sismografo;
    
    @OneToMany(mappedBy = "cambioEstadoSismografo", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MotivoFueraServicio> motivosFueraServicio = new ArrayList<>();
    
    // Métodos de negocio migrados de C#
    public boolean esActual() {
        return fechaHoraFin == null;
    }
    
    public void setFechaFin(LocalDateTime fechaHoraFin) {
        this.fechaHoraFin = fechaHoraFin;
    }
    
    /**
     * Crea motivos fuera de servicio a partir de lista de tipos y comentarios.
     * Migrado desde C# crearMotivosFueraServicio
     */
    public void crearMotivosFueraServicio(List<MotivoTipo> tiposMotivos, List<String> comentarios) {
        if (tiposMotivos == null || comentarios == null || tiposMotivos.size() != comentarios.size()) {
            throw new IllegalArgumentException("Las listas deben tener el mismo tamaño");
        }
        
        this.motivosFueraServicio.clear();
        
        for (int i = 0; i < tiposMotivos.size(); i++) {
            MotivoFueraServicio motivo = MotivoFueraServicio.builder()
                    .motivoTipo(tiposMotivos.get(i))
                    .comentario(comentarios.get(i))
                    .cambioEstadoSismografo(this)
                    .build();
            this.motivosFueraServicio.add(motivo);
        }
    }
}
