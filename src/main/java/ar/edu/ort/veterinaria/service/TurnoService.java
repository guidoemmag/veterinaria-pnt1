package ar.edu.ort.veterinaria.service;

import ar.edu.ort.veterinaria.dto.TurnoDTO;
import ar.edu.ort.veterinaria.model.Turno;
import ar.edu.ort.veterinaria.repository.MascotaRepository;
import ar.edu.ort.veterinaria.repository.TurnoRepository;
import ar.edu.ort.veterinaria.repository.VeterinarioRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

/**
 * La agenda de turnos: acá están las reglas de negocio principales del sistema.
 */
@Service
public class TurnoService {

    private final TurnoRepository turnoRepository;
    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;

    public TurnoService(TurnoRepository turnoRepository, MascotaRepository mascotaRepository,
                        VeterinarioRepository veterinarioRepository) {
        this.turnoRepository = turnoRepository;
        this.mascotaRepository = mascotaRepository;
        this.veterinarioRepository = veterinarioRepository;
    }

    public List<Turno> obtenerTodos() {
        return turnoRepository.findAll();
    }

    public String crear(TurnoDTO dto) {
        if (dto.getMascotaId() == null || !mascotaRepository.existsById(dto.getMascotaId())) {
            return "Hay que elegir una mascota existente";
        }
        if (dto.getVeterinarioId() == null || !veterinarioRepository.existsById(dto.getVeterinarioId())) {
            return "Hay que elegir un veterinario existente";
        }
        if (dto.getMotivo() == null || dto.getMotivo().trim().isEmpty()) {
            return "El motivo de la consulta es obligatorio";
        }
        LocalDateTime fechaHora = dto.getFechaHora();
        if (fechaHora == null) {
            return "Hay que elegir día y horario";
        }

        // Regla 1: no se dan turnos en el pasado.
        if (fechaHora.isBefore(LocalDateTime.now())) {
            return "No se puede dar un turno en el pasado";
        }
        // Regla 2: los domingos no se atiende.
        if (fechaHora.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return "La veterinaria no atiende los domingos";
        }
        // Regla 3: horario de 9 a 18 (el último turno es 17:30).
        if (fechaHora.getHour() < 9 || fechaHora.getHour() >= 18) {
            return "El horario de atención es de 9 a 18 hs";
        }
        // Regla 4: turnos cada 30 minutos.
        if (fechaHora.getMinute() != 0 && fechaHora.getMinute() != 30) {
            return "Los turnos son cada 30 minutos (en punto o y media)";
        }
        // Regla 5: el veterinario no puede tener dos turnos a la misma hora.
        for (Turno t : turnoRepository.findByVeterinarioIdAndFechaHora(dto.getVeterinarioId(), fechaHora)) {
            if (!t.getEstado().equals("CANCELADO")) {
                return "El veterinario ya tiene un turno a esa hora";
            }
        }
        // Regla 6: la mascota tampoco puede tener dos turnos a la misma hora.
        for (Turno t : turnoRepository.findByMascotaIdAndFechaHora(dto.getMascotaId(), fechaHora)) {
            if (!t.getEstado().equals("CANCELADO")) {
                return "La mascota ya tiene un turno a esa hora";
            }
        }

        Turno turno = new Turno();
        turno.setMascotaId(dto.getMascotaId());
        turno.setVeterinarioId(dto.getVeterinarioId());
        turno.setFechaHora(fechaHora);
        turno.setMotivo(dto.getMotivo().trim());
        turno.setEstado("PENDIENTE"); // todo turno nuevo nace pendiente
        turnoRepository.save(turno);
        return null;
    }

    public String cancelar(Long id) {
        Turno turno = turnoRepository.findById(id).orElse(null);
        if (turno == null) {
            return "No existe el turno";
        }
        // Regla 7: sólo se cancela un turno pendiente.
        if (!turno.getEstado().equals("PENDIENTE")) {
            return "Sólo se puede cancelar un turno pendiente";
        }
        // Los turnos no se borran: se cancelan, para no perder la información.
        turno.setEstado("CANCELADO");
        turnoRepository.save(turno);
        return null;
    }

    public String atender(TurnoDTO dto) {
        Turno turno = turnoRepository.findById(dto.getId()).orElse(null);
        if (turno == null) {
            return "No existe el turno";
        }
        // Regla 8: sólo se atiende un turno pendiente, cuyo horario ya llegó, y con diagnóstico.
        if (!turno.getEstado().equals("PENDIENTE")) {
            return "Sólo se puede atender un turno pendiente";
        }
        if (turno.getFechaHora().isAfter(LocalDateTime.now())) {
            return "No se puede atender un turno que todavía no llegó";
        }
        if (dto.getDiagnostico() == null || dto.getDiagnostico().trim().isEmpty()) {
            return "El diagnóstico es obligatorio";
        }
        turno.setDiagnostico(dto.getDiagnostico().trim());
        turno.setEstado("ATENDIDO");
        turnoRepository.save(turno);
        return null;
    }
}
