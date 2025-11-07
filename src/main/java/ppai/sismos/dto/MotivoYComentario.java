package ppai.sismos.dto;

import ppai.sismos.models.MotivoTipo;

/**
 * DTO para representar un motivo con su comentario.
 * Usado para transferir datos desde la interfaz al gestor.
 */
public record MotivoYComentario(
    int motivoIndex,
    String comentario,
    MotivoTipo motivo
) {
    public MotivoYComentario(int motivoIndex, String comentario) {
        this(motivoIndex, comentario, null);
    }
}
