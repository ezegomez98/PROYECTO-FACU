package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad Empleado - Representa a los empleados del sistema.
 * Migrado desde C# PPAISismos.Entidades.Empleado
 */
@Entity
@Table(name = "empleados")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Empleado {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nombre;
    
    @Column(nullable = false)
    private String apellido;
    
    @Column(unique = true)
    private String mail;
    
    private String telefono;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rol_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Rol rol;
}
