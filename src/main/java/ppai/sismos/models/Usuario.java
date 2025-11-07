package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad Usuario - Representa las credenciales de acceso de empleados.
 */
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nombre_usuario", nullable = false, unique = true)
    private String nombreUsuario;
    
    @Column(nullable = false)
    private String contrasena;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empleado_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empleado empleado;
    
    public Empleado getEmpleado() {
        return empleado;
    }
}
