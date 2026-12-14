package ar.edu.ort.veterinaria.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Usuario del sistema (personal de la veterinaria) para el login.
// El rol decide qué puede hacer cada uno: ADMIN, RECEPCION o VETERINARIO.
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String email;
    private String clave;
    private String rol;              // ADMIN, RECEPCION o VETERINARIO
}
