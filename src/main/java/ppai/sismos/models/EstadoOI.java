package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad EstadoOI - Representa los estados de las órdenes de inspección.
 * Valores posibles: "Realizada", "Cerrada"
 */
@Entity
@Table(name = "estados_oi")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoOI {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String nombre;
    
    public boolean esRealizada() {
        return "Realizada".equals(nombre);
    }
    
    public boolean esCerrada() {
        return "Cerrada".equals(nombre);
    }
}
