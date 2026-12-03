package ar.edu.ort.veterinaria.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Se mapea con la tabla "duenos" de la base.
@Entity
@Table(name = "duenos")
@Getter
@Setter
@NoArgsConstructor
public class Dueno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // autoincremental
    private Long id;

    private String nombre;
    private String apellido;
    private String dni;
    private String telefono;
    private String email;
}
