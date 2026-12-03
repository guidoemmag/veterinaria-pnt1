package ar.edu.ort.veterinaria.controller;

import ar.edu.ort.veterinaria.dto.VeterinarioDTO;
import ar.edu.ort.veterinaria.model.Veterinario;
import ar.edu.ort.veterinaria.service.VeterinarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/veterinarios")
public class VeterinarioController {

    private final VeterinarioService veterinarioService;

    public VeterinarioController(VeterinarioService veterinarioService) {
        this.veterinarioService = veterinarioService;
    }

    @GetMapping
    public List<Veterinario> obtenerVeterinarios() {
        return veterinarioService.obtenerTodos();
    }

    @PostMapping
    public ResponseEntity<String> crearVeterinario(@RequestBody VeterinarioDTO dto) {
        String error = veterinarioService.crear(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body("Veterinario creado");
    }

    @PutMapping
    public ResponseEntity<String> modificarVeterinario(@RequestBody VeterinarioDTO dto) {
        String error = veterinarioService.modificar(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Veterinario modificado");
    }

    @DeleteMapping
    public ResponseEntity<String> eliminarVeterinario(@RequestBody VeterinarioDTO dto) {
        String error = veterinarioService.eliminar(dto.getId());
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Veterinario eliminado");
    }
}
