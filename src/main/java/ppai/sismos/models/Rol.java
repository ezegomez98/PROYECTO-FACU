package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad Rol - Representa los roles de empleados en el sistema.
 * Migrado desde C# PPAISismos.Entidades.Rol
 */
@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rol {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String nombre;
    
    @Column(name = "descripcion_rol")
    private String descripcionRol;
    
    // Método de negocio migrado de C#
    public boolean esResponsable() {
        return "ResponsableEnReparacion".equals(nombre);
    }
}
