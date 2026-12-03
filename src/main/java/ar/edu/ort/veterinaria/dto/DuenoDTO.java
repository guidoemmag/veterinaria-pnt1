package ar.edu.ort.veterinaria.dto;

import lombok.Getter;
import lombok.Setter;

// Lo que llega en el body. El id viene vacío al crear y con valor al modificar o eliminar.
@Getter
@Setter
public class DuenoDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String dni;
    private String telefono;
    private String email;
}
