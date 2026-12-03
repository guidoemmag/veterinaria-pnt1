package ar.edu.ort.veterinaria.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "mascotas")
@Getter
@Setter
@NoArgsConstructor
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String especie;          // PERRO, GATO, AVE, CONEJO u OTRO
    private String raza;
    private LocalDate fechaNacimiento;
    private Long duenoId;            // clave foránea: el id del dueño
}
