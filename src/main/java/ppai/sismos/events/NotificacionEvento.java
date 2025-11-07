package ppai.sismos.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionEvento {
    private Long ordenId;
    private String textoNotificacion;
    private String dominioNotificacion;
    private LocalDateTime fechaHora;
}
