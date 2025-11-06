package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad EstadoSismografo - Representa los estados de los sismógrafos.
 * Valores posibles: "Operativo", "FueraDeServicio"
 * Migrado desde C# PPAISismos.Entidades.EstadoSismografo
 */
@Entity
@Table(name = "estados_sismografo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoSismografo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String nombre;
    
    // Método de negocio migrado de C#
    public boolean esFueraServicio() {
        return "FueraDeServicio".equals(nombre);
    }
}
