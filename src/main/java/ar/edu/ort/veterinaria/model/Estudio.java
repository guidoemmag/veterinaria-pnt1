package ar.edu.ort.veterinaria.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Estudio complementario que pide un veterinario: de sangre, de orina, una radiografía...
// Nace SOLICITADO y pasa a CON_RESULTADO cuando se carga el resultado.
@Entity
@Table(name = "estudios")
@Getter
@Setter
@NoArgsConstructor
public class Estudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long mascotaId;          // clave foránea: el id de la mascota
    private Long veterinarioId;      // clave foránea: el veterinario que lo pidió
    private String tipo;             // SANGRE, ORINA, RADIOGRAFIA o ECOGRAFIA
    private LocalDate fechaSolicitud;
    private String estado;           // SOLICITADO o CON_RESULTADO
    private String resultado;        // se completa cuando llega el resultado
    private LocalDate fechaResultado;
}
