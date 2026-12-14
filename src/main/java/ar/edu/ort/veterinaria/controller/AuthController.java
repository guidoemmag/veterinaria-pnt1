package ar.edu.ort.veterinaria.controller;

import ar.edu.ort.veterinaria.dto.LoginDTO;
import ar.edu.ort.veterinaria.model.Usuario;
import ar.edu.ort.veterinaria.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/login")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST (y no GET) para que la clave viaje en el body y no se vea en la URL.
    // Si el login es correcto devuelve el ROL del usuario (ADMIN, RECEPCION o VETERINARIO),
    // que el front usa para saber qué mostrar.
    @PostMapping
    public ResponseEntity<String> login(@RequestBody LoginDTO dto) {
        Usuario usuario = authService.login(dto);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email o clave incorrectos"); // 401
        }
        return ResponseEntity.ok(usuario.getRol()); // 200
    }
}
