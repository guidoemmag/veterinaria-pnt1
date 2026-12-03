package ar.edu.ort.veterinaria.service;

import ar.edu.ort.veterinaria.dto.LoginDTO;
import ar.edu.ort.veterinaria.model.Usuario;
import ar.edu.ort.veterinaria.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /** Devuelve el usuario si el email y la clave son correctos; si no, null. */
    public Usuario login(LoginDTO dto) {
        List<Usuario> usuarios = usuarioRepository.findByEmail(dto.getEmail());
        if (usuarios.isEmpty()) {
            return null;
        }
        Usuario usuario = usuarios.get(0);
        if (!usuario.getClave().equals(dto.getClave())) {
            return null;
        }
        return usuario;
    }
}
