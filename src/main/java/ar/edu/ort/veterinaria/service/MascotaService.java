package ar.edu.ort.veterinaria.service;

import ar.edu.ort.veterinaria.dto.MascotaDTO;
import ar.edu.ort.veterinaria.model.Mascota;
import ar.edu.ort.veterinaria.repository.DuenoRepository;
import ar.edu.ort.veterinaria.repository.MascotaRepository;
import ar.edu.ort.veterinaria.repository.TurnoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final DuenoRepository duenoRepository;
    private final TurnoRepository turnoRepository;

    public MascotaService(MascotaRepository mascotaRepository, DuenoRepository duenoRepository,
                          TurnoRepository turnoRepository) {
        this.mascotaRepository = mascotaRepository;
        this.duenoRepository = duenoRepository;
        this.turnoRepository = turnoRepository;
    }

    public List<Mascota> obtenerTodas() {
        return mascotaRepository.findAll();
    }

    public String crear(MascotaDTO dto) {
        String error = validar(dto);
        if (error != null) {
            return error;
        }
        Mascota mascota = new Mascota();
        copiarDatos(dto, mascota);
        mascotaRepository.save(mascota);
        return null;
    }

    public String modificar(MascotaDTO dto) {
        Mascota mascota = mascotaRepository.findById(dto.getId()).orElse(null);
        if (mascota == null) {
            return "No existe la mascota";
        }
        String error = validar(dto);
        if (error != null) {
            return error;
        }
        copiarDatos(dto, mascota);
        mascotaRepository.save(mascota);
        return null;
    }

    public String eliminar(Long id) {
        Mascota mascota = mascotaRepository.findById(id).orElse(null);
        if (mascota == null) {
            return "No existe la mascota";
        }
        // Regla: una mascota con turnos no se elimina, para no perder su historia clínica.
        if (!turnoRepository.findByMascotaId(id).isEmpty()) {
            return "No se puede eliminar a " + mascota.getNombre()
                    + " porque tiene turnos registrados (es su historia clínica)";
        }
        mascotaRepository.delete(mascota);
        return null;
    }

    private String validar(MascotaDTO dto) {
        if (dto.getNombre() == null || dto.getNombre().trim().isEmpty()) {
            return "El nombre de la mascota es obligatorio";
        }
        if (dto.getEspecie() == null || dto.getEspecie().isEmpty()) {
            return "La especie es obligatoria";
        }
        if (dto.getFechaNacimiento() != null && dto.getFechaNacimiento().isAfter(LocalDate.now())) {
            return "La fecha de nacimiento no puede ser futura";
        }
        // El dueño tiene que existir.
        if (dto.getDuenoId() == null || !duenoRepository.existsById(dto.getDuenoId())) {
            return "Hay que elegir un dueño existente";
        }
        return null;
    }

    private void copiarDatos(MascotaDTO dto, Mascota mascota) {
        mascota.setNombre(dto.getNombre().trim());
        mascota.setEspecie(dto.getEspecie());
        mascota.setRaza(dto.getRaza());
        mascota.setFechaNacimiento(dto.getFechaNacimiento());
        mascota.setDuenoId(dto.getDuenoId());
    }
}
