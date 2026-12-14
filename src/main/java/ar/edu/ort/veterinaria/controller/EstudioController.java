package ar.edu.ort.veterinaria.controller;

import ar.edu.ort.veterinaria.dto.EstudioDTO;
import ar.edu.ort.veterinaria.model.Estudio;
import ar.edu.ort.veterinaria.service.EstudioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estudios")
public class EstudioController {

    private final EstudioService estudioService;

    public EstudioController(EstudioService estudioService) {
        this.estudioService = estudioService;
    }

    @GetMapping
    public List<Estudio> obtenerEstudios() {
        return estudioService.obtenerTodos();
    }

    @PostMapping
    public ResponseEntity<String> solicitarEstudio(@RequestBody EstudioDTO dto) {
        String error = estudioService.solicitar(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body("Estudio solicitado");
    }

    // PATCH porque sólo se modifica una parte del estudio (el resultado y el estado).
    @PatchMapping("/resultado")
    public ResponseEntity<String> cargarResultado(@RequestBody EstudioDTO dto) {
        String error = estudioService.cargarResultado(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Resultado cargado");
    }
}
