package ar.edu.ort.veterinaria.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

// Sirve para dar un turno (mascota, veterinario, fecha y motivo),
// para cancelarlo (sólo el id) y para atenderlo (id + diagnóstico).
@Getter
@Setter
public class TurnoDTO {
    private Long id;
    private Long mascotaId;
    private Long veterinarioId;
    private LocalDateTime fechaHora;
    private String motivo;
    private String diagnostico;
}
