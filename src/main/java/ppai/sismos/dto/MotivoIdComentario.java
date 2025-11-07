package ppai.sismos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para recibir motivo (por id) y comentario desde una API REST.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MotivoIdComentario {
    private Long motivoId;
    private String comentario;
}
