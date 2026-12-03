package ar.edu.ort.veterinaria.repository;

import ar.edu.ort.veterinaria.model.Turno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TurnoRepository extends JpaRepository<Turno, Long> {

    // Turnos de un veterinario en un horario exacto.
    List<Turno> findByVeterinarioIdAndFechaHora(Long veterinarioId, LocalDateTime fechaHora);

    // Turnos de una mascota en un horario exacto.
    List<Turno> findByMascotaIdAndFechaHora(Long mascotaId, LocalDateTime fechaHora);

    List<Turno> findByMascotaId(Long mascotaId);

    List<Turno> findByVeterinarioId(Long veterinarioId);
}
