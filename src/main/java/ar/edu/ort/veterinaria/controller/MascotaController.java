package ar.edu.ort.veterinaria.controller;

import ar.edu.ort.veterinaria.dto.MascotaDTO;
import ar.edu.ort.veterinaria.model.Mascota;
import ar.edu.ort.veterinaria.service.MascotaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @GetMapping
    public List<Mascota> obtenerMascotas() {
        return mascotaService.obtenerTodas();
    }

    @PostMapping
    public ResponseEntity<String> crearMascota(@RequestBody MascotaDTO dto) {
        String error = mascotaService.crear(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body("Mascota creada");
    }

    @PutMapping
    public ResponseEntity<String> modificarMascota(@RequestBody MascotaDTO dto) {
        String error = mascotaService.modificar(dto);
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Mascota modificada");
    }

    @DeleteMapping
    public ResponseEntity<String> eliminarMascota(@RequestBody MascotaDTO dto) {
        String error = mascotaService.eliminar(dto.getId());
        if (error != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        return ResponseEntity.ok("Mascota eliminada");
    }
}
