package ppai.sismos.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "identificacion_sismografo", nullable = false)
    private String identificacionSismografo;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "motivos_y_comentarios", columnDefinition = "TEXT", nullable = false)
    private String motivosYComentarios;
}
