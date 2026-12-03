package ar.edu.ort.veterinaria.controller;

import ar.edu.ort.veterinaria.dto.DuenoDTO;
import ar.edu.ort.veterinaria.model.Dueno;
import ar.edu.ort.veterinaria.service.DuenoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/duenos")
public class DuenoController {

    private final DuenoService duenoService;

    public DuenoController(DuenoService duenoService) {
        this.duenoService = duenoService;
    }

    @GetMapping
    public List<Dueno> obtenerDuenos() {
        return duenoService.obtenerTodos();
    }

    @PostMapping
    public ResponseEntity<String> crearDueno(@RequestBody DuenoDTO dto) {
        String error = duenoService.crear(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error); // 400
        }
        return ResponseEntity.status(HttpStatus.CREATED).body("Dueño creado"); // 201
    }

    @PutMapping
    public ResponseEntity<String> modificarDueno(@RequestBody DuenoDTO dto) {
        String error = duenoService.modificar(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Dueño modificado");
    }

    @DeleteMapping
    public ResponseEntity<String> eliminarDueno(@RequestBody DuenoDTO dto) {
        String error = duenoService.eliminar(dto.getId());
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Dueño eliminado");
    }
}
