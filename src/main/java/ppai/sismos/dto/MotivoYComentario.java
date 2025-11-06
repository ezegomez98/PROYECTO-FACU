package ppai.sismos.dto;

import ppai.sismos.models.MotivoTipo;

/**
 * DTO para representar un motivo con su comentario.
 * Migrado desde C# tuple (int motivoIndex, string comentario)
 * Usado para transferir datos desde la interfaz al gestor.
 */
public record MotivoYComentario(
    int motivoIndex,
    String comentario,
    MotivoTipo motivo
) {
    // Constructor sin motivo (se llena después de consultar BD)
    public MotivoYComentario(int motivoIndex, String comentario) {
        this(motivoIndex, comentario, null);
    }
}
