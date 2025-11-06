package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad OrdenDeInspeccion - Representa una orden de inspección
 * asignada a un empleado para una estación sismológica.
 * Migrado desde C# PPAISismos.Entidades.OrdenDeInspeccion
 */
@Entity
@Table(name = "ordenes_inspeccion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenDeInspeccion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "numero_orden", unique = true)
    private Integer numeroOrden;
    
    @Column(name = "fecha_hora_inicio")
    private LocalDateTime fechaHoraInicio;
    
    @Column(name = "fecha_hora_finalizacion")
    private LocalDateTime fechaHoraFinalizacion;
    
    @Column(name = "fecha_hora_cierre")
    private LocalDateTime fechaHoraCierre;
    
    @Column(name = "observacion_cierre", columnDefinition = "TEXT")
    private String observacionCierre;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empleado_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empleado empleado;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado_oi_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EstadoOI estadoOI;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estacion_sismologica_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EstacionSismologica estacionSismologica;
    
    // Métodos de negocio migrados de C#
    
    /**
     * Verifica si la orden pertenece al empleado especificado.
     */
    public boolean esDeEmpleado(Empleado empleadoLogueado) {
        return empleado != null && empleado.getId().equals(empleadoLogueado.getId());
    }
    
    /**
     * Verifica si la orden está en estado "Realizada".
     */
    public boolean verificarOIRealizada() {
        return estadoOI != null && estadoOI.esRealizada();
    }
    
    /**
     * Obtiene la estación sismológica asociada.
     */
    public EstacionSismologica obtenerES() {
        return estacionSismologica;
    }
    
    /**
     * Obtiene el nombre de la estación sismológica.
     */
    public String getNombreES() {
        return estacionSismologica != null ? estacionSismologica.getNombre() : null;
    }
    
    /**
     * Obtiene la fecha de finalización de la orden.
     */
    public LocalDateTime getFechaFinalizacion() {
        return fechaHoraFinalizacion;
    }
    
    /**
     * Obtiene el nombre del estado de la orden.
     */
    public String getNombreEstadoOI() {
        return estadoOI != null ? estadoOI.getNombre() : null;
    }
    
    /**
     * Cierra la orden de inspección poniendo sismógrafos fuera de servicio.
     * Migrado desde C# cerrarOI
     */
    public void cerrarOI(LocalDateTime fechaHoraActual,
                        String observacion,
                        Empleado responsableInspeccion,
                        EstadoOI estadoCerrada,
                        EstadoSismografo estadoSismografoFueraServicio,
                        List<String> identificadoresSismografos,
                        List<Sismografo> sismografosEstacion,
                        List<MotivoTipo> tiposMotivos,
                        List<String> comentarios) {
        
        // Actualizar datos de la orden
        this.fechaHoraCierre = fechaHoraActual;
        this.observacionCierre = observacion;
        this.estadoOI = estadoCerrada;
        
        // Poner sismógrafos fuera de servicio
        for (String identificador : identificadoresSismografos) {
            Sismografo sismografo = sismografosEstacion.stream()
                    .filter(s -> identificador.equals(s.getIdentificador()))
                    .findFirst()
                    .orElse(null);
            
            if (sismografo != null) {
                sismografo.ponerSismografoFueraServicio(
                        fechaHoraActual,
                        responsableInspeccion,
                        estadoSismografoFueraServicio,
                        tiposMotivos,
                        comentarios
                );
            }
        }
    }
}
