package ar.edu.ort.veterinaria.dto;

import lombok.Getter;
import lombok.Setter;

// Sirve para pedir un estudio (mascota, veterinario y tipo)
// y para cargarle el resultado (id + resultado).
@Getter
@Setter
public class EstudioDTO {
    private Long id;
    private Long mascotaId;
    private Long veterinarioId;
    private String tipo;
    private String resultado;
}
