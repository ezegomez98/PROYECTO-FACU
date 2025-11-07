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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orden_id")
    private OrdenDeInspeccion orden;

    @Column(name = "sistema_destino")
    private String sistemaDestino;

    @Column(name = "destinatario")
    private String destinatario;

    @Column(name = "estado")
    private String estado;

    @Column(name = "intentos")
    private Integer intentos;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "fecha_envio")
    private LocalDateTime fechaEnvio;
}
