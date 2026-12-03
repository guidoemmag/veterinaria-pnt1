package ar.edu.ort.veterinaria.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "turnos")
@Getter
@Setter
@NoArgsConstructor
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long mascotaId;          // clave foránea: el id de la mascota
    private Long veterinarioId;      // clave foránea: el id del veterinario
    private LocalDateTime fechaHora;
    private String motivo;
    private String estado;           // PENDIENTE, ATENDIDO o CANCELADO
    private String diagnostico;      // se completa al atender (historia clínica)
}
