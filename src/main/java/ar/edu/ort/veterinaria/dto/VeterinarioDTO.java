package ar.edu.ort.veterinaria.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VeterinarioDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String matricula;
    private String especialidad;
}
