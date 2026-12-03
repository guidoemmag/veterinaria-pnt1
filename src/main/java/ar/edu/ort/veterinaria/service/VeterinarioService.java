package ar.edu.ort.veterinaria.service;

import ar.edu.ort.veterinaria.dto.VeterinarioDTO;
import ar.edu.ort.veterinaria.model.Veterinario;
import ar.edu.ort.veterinaria.repository.TurnoRepository;
import ar.edu.ort.veterinaria.repository.VeterinarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VeterinarioService {

    private final VeterinarioRepository veterinarioRepository;
    private final TurnoRepository turnoRepository;

    public VeterinarioService(VeterinarioRepository veterinarioRepository, TurnoRepository turnoRepository) {
        this.veterinarioRepository = veterinarioRepository;
        this.turnoRepository = turnoRepository;
    }

    public List<Veterinario> obtenerTodos() {
        return veterinarioRepository.findAll();
    }

    public String crear(VeterinarioDTO dto) {
        String error = validar(dto);
        if (error != null) {
            return error;
        }
        // Regla: la matrícula no se repite.
        if (!veterinarioRepository.findByMatricula(dto.getMatricula()).isEmpty()) {
            return "Ya hay un veterinario con la matrícula " + dto.getMatricula();
        }
        Veterinario veterinario = new Veterinario();
        copiarDatos(dto, veterinario);
        veterinarioRepository.save(veterinario);
        return null;
    }

    public String modificar(VeterinarioDTO dto) {
        Veterinario veterinario = veterinarioRepository.findById(dto.getId()).orElse(null);
        if (veterinario == null) {
            return "No existe el veterinario";
        }
        String error = validar(dto);
        if (error != null) {
            return error;
        }
        for (Veterinario otro : veterinarioRepository.findByMatricula(dto.getMatricula())) {
            if (!otro.getId().equals(dto.getId())) {
                return "Ya hay otro veterinario con la matrícula " + dto.getMatricula();
            }
        }
        copiarDatos(dto, veterinario);
        veterinarioRepository.save(veterinario);
        return null;
    }

    public String eliminar(Long id) {
        Veterinario veterinario = veterinarioRepository.findById(id).orElse(null);
        if (veterinario == null) {
            return "No existe el veterinario";
        }
        if (!turnoRepository.findByVeterinarioId(id).isEmpty()) {
            return "No se puede eliminar al veterinario " + veterinario.getApellido()
                    + " porque tiene turnos registrados";
        }
        veterinarioRepository.delete(veterinario);
        return null;
    }

    private String validar(VeterinarioDTO dto) {
        if (vacio(dto.getNombre()) || vacio(dto.getApellido())) {
            return "El nombre y el apellido son obligatorios";
        }
        if (vacio(dto.getMatricula()) || !dto.getMatricula().startsWith("MP-")) {
            return "La matrícula es obligatoria y empieza con MP- (por ejemplo MP-1234)";
        }
        if (vacio(dto.getEspecialidad())) {
            return "La especialidad es obligatoria";
        }
        return null;
    }

    private boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void copiarDatos(VeterinarioDTO dto, Veterinario veterinario) {
        veterinario.setNombre(dto.getNombre().trim());
        veterinario.setApellido(dto.getApellido().trim());
        veterinario.setMatricula(dto.getMatricula().trim());
        veterinario.setEspecialidad(dto.getEspecialidad().trim());
    }
}
