package ar.edu.ort.veterinaria.repository;

import ar.edu.ort.veterinaria.model.Dueno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DuenoRepository extends JpaRepository<Dueno, Long> {

    // Spring arma el SELECT a partir del nombre: SELECT * FROM duenos WHERE dni = ?
    List<Dueno> findByDni(String dni);
}
