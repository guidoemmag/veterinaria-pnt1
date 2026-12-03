package ar.edu.ort.veterinaria.repository;

import ar.edu.ort.veterinaria.model.Veterinario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VeterinarioRepository extends JpaRepository<Veterinario, Long> {

    List<Veterinario> findByMatricula(String matricula);
}
