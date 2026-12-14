package ar.edu.ort.veterinaria.service;

import ar.edu.ort.veterinaria.dto.EstudioDTO;
import ar.edu.ort.veterinaria.model.Estudio;
import ar.edu.ort.veterinaria.repository.EstudioRepository;
import ar.edu.ort.veterinaria.repository.MascotaRepository;
import ar.edu.ort.veterinaria.repository.VeterinarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EstudioService {

    private final EstudioRepository estudioRepository;
    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;

    public EstudioService(EstudioRepository estudioRepository, MascotaRepository mascotaRepository,
                          VeterinarioRepository veterinarioRepository) {
        this.estudioRepository = estudioRepository;
        this.mascotaRepository = mascotaRepository;
        this.veterinarioRepository = veterinarioRepository;
    }

    public List<Estudio> obtenerTodos() {
        return estudioRepository.findAll();
    }

    public String solicitar(EstudioDTO dto) {
        if (dto.getMascotaId() == null || !mascotaRepository.existsById(dto.getMascotaId())) {
            return "Hay que elegir una mascota existente";
        }
        if (dto.getVeterinarioId() == null || !veterinarioRepository.existsById(dto.getVeterinarioId())) {
            return "Hay que elegir el veterinario que pide el estudio";
        }
        // El tipo tiene que ser uno de los que hace la veterinaria.
        String tipo = dto.getTipo();
        if (tipo == null || !(tipo.equals("SANGRE") || tipo.equals("ORINA")
                || tipo.equals("RADIOGRAFIA") || tipo.equals("ECOGRAFIA"))) {
            return "Hay que elegir un tipo de estudio válido";
        }

        Estudio estudio = new Estudio();
        estudio.setMascotaId(dto.getMascotaId());
        estudio.setVeterinarioId(dto.getVeterinarioId());
        estudio.setTipo(tipo);
        estudio.setFechaSolicitud(LocalDate.now());
        estudio.setEstado("SOLICITADO"); // todo estudio nuevo nace sin resultado
        estudioRepository.save(estudio);
        return null;
    }

    public String cargarResultado(EstudioDTO dto) {
        Estudio estudio = estudioRepository.findById(dto.getId()).orElse(null);
        if (estudio == null) {
            return "No existe el estudio";
        }
        // Regla: el resultado se carga una sola vez y no puede estar vacío.
        if (!estudio.getEstado().equals("SOLICITADO")) {
            return "Ese estudio ya tiene el resultado cargado";
        }
        if (dto.getResultado() == null || dto.getResultado().trim().isEmpty()) {
            return "El resultado es obligatorio";
        }
        estudio.setResultado(dto.getResultado().trim());
        estudio.setFechaResultado(LocalDate.now());
        estudio.setEstado("CON_RESULTADO");
        estudioRepository.save(estudio);
        return null;
    }
}
