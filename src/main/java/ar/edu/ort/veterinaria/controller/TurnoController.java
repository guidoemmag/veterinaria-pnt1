package ar.edu.ort.veterinaria.controller;

import ar.edu.ort.veterinaria.dto.TurnoDTO;
import ar.edu.ort.veterinaria.model.Turno;
import ar.edu.ort.veterinaria.service.TurnoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turnos")
public class TurnoController {

    private final TurnoService turnoService;

    public TurnoController(TurnoService turnoService) {
        this.turnoService = turnoService;
    }

    @GetMapping
    public List<Turno> obtenerTurnos() {
        return turnoService.obtenerTodos();
    }

    @PostMapping
    public ResponseEntity<String> crearTurno(@RequestBody TurnoDTO dto) {
        String error = turnoService.crear(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body("Turno registrado");
    }

    // PATCH porque se modifica sólo una parte del turno (el estado).
    // Como hay dos PATCH, cada uno lleva su propio path.
    @PatchMapping("/cancelar")
    public ResponseEntity<String> cancelarTurno(@RequestBody TurnoDTO dto) {
        String error = turnoService.cancelar(dto.getId());
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Turno cancelado");
    }

    @PatchMapping("/atender")
    public ResponseEntity<String> atenderTurno(@RequestBody TurnoDTO dto) {
        String error = turnoService.atender(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Atención registrada");
    }
}
