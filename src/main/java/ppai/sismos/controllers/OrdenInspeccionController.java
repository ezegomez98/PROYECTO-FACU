package ppai.sismos.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ppai.sismos.dto.CerrarOrdenRequest;
import ppai.sismos.services.GestorCierreOI;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenInspeccionController {
    private final GestorCierreOI gestor;

    @PostMapping("/{id}/cerrar")
    public ResponseEntity<?> cerrarOrden(@PathVariable("id") Long id, @RequestBody CerrarOrdenRequest req) {
        try {
            boolean ok = gestor.cerrarOrdenPorId(id, req.getObservacion(), req.getMotivos());
            if (ok) return ResponseEntity.ok().body("Orden cerrada");
            else return ResponseEntity.badRequest().body("Datos insuficientes para cerrar la orden");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}
