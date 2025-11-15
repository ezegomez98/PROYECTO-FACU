package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Sismografo - Representa un equipo sismógrafo instalado en una estación.
 */
@Entity
@Table(name = "sismografos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sismografo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "identificador_sismografo", nullable = false, unique = true)
    private String identificadorSismografo;
    
    @Column(name = "nro_serie", unique = true)
    private String nroSerie;
    
    @Column(name = "fecha_adquisicion")
    private LocalDate fechaAdquisicion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estacion_sismologica_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EstacionSismologica estacionSismologica;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado_sismografo_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EstadoSismografo estadoSismografo;
    
    @OneToMany(mappedBy = "sismografo", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CambioEstadoSismografo> listaCambioEstadoSismografo = new ArrayList<>();
    
    /**
     * Verifica si el sismógrafo pertenece a la estación especificada.
     */
    public boolean esTuES(EstacionSismologica estacion) {
        return estacionSismologica != null && 
               estacionSismologica.getId().equals(estacion.getId());
    }
    
    /**
     * Obtiene el identificador del sismógrafo.
     */
    public String getIdentificador() {
        return identificadorSismografo;
    }
    
    /**
     * Pone el sismógrafo fuera de servicio creando un nuevo cambio de estado.
     */
    public void ponerSismografoFueraServicio(LocalDateTime fechaHoraActual, 
                                             Empleado responsableInspeccion,
                                             EstadoSismografo estadoFueraServicio,
                                             List<MotivoTipo> tiposMotivos,
                                             List<String> comentarios) {
        // Buscar cambio de estado actual y finalizarlo
        CambioEstadoSismografo cambioActual = buscarCambioEstadoActual();
        if (cambioActual != null) {
            cambioActual.setFechaFin(fechaHoraActual);
        }
        
        // Crear nuevo cambio de estado fuera de servicio
        CambioEstadoSismografo nuevoCambio = CambioEstadoSismografo.builder()
                .fechaHoraInicio(fechaHoraActual)
                .fechaHoraFin(null)
                .estadoSismografo(estadoFueraServicio)
                .responsableInspeccion(responsableInspeccion)
                .sismografo(this)
                .motivosFueraServicio(new ArrayList<>())
                .build();
        
        // Crear motivos asociados
        nuevoCambio.crearMotivosFueraServicio(tiposMotivos, comentarios);
        
        // Agregar a la lista
        this.listaCambioEstadoSismografo.add(nuevoCambio);
    }
    
    /**
     * Busca el cambio de estado actual (sin fecha fin).
     */
    public CambioEstadoSismografo buscarCambioEstadoActual() {
        return listaCambioEstadoSismografo.stream()
                .filter(CambioEstadoSismografo::esActual)
                .findFirst()
                .orElse(null);
    }
}
