package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad MotivoTipo - Representa el catálogo de tipos de motivos
 * por los cuales un sismógrafo queda fuera de servicio.
 * Migrado desde C# PPAISismos.Entidades.MotivoTipo
 */
@Entity
@Table(name = "motivos_tipo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MotivoTipo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String descripcion;
    
    // Método de negocio migrado de C#
    public String getDescripcion() {
        return descripcion;
    }
}
