package ar.edu.ort.veterinaria.repository;

import ar.edu.ort.veterinaria.model.Estudio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstudioRepository extends JpaRepository<Estudio, Long> {

    List<Estudio> findByMascotaId(Long mascotaId);
}
