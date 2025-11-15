package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad EstadoSismografo - Representa los estados de los sismógrafos.
 * Valores posibles: "Operativo", "FueraDeServicio"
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

    @OneToMany(mappedBy = "estadoSismografo", cascade = CascadeType.ALL)
    private java.util.List<Sismografo> sismografos;
    
    public boolean esFueraServicio() {
        return "FueraDeServicio".equals(nombre);
    }
}
