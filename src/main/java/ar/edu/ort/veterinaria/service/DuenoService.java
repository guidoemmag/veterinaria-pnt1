package ar.edu.ort.veterinaria.service;

import ar.edu.ort.veterinaria.dto.DuenoDTO;
import ar.edu.ort.veterinaria.model.Dueno;
import ar.edu.ort.veterinaria.repository.DuenoRepository;
import ar.edu.ort.veterinaria.repository.MascotaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de negocio de los dueños.
 * Los métodos que guardan devuelven null si salió bien, o el mensaje de error si algo está mal.
 */
@Service
public class DuenoService {

    private final DuenoRepository duenoRepository;
    private final MascotaRepository mascotaRepository;

    public DuenoService(DuenoRepository duenoRepository, MascotaRepository mascotaRepository) {
        this.duenoRepository = duenoRepository;
        this.mascotaRepository = mascotaRepository;
    }

    public List<Dueno> obtenerTodos() {
        return duenoRepository.findAll();
    }

    public String crear(DuenoDTO dto) {
        String error = validar(dto);
        if (error != null) {
            return error;
        }
        // Regla: no puede haber dos dueños con el mismo DNI.
        if (!duenoRepository.findByDni(dto.getDni()).isEmpty()) {
            return "Ya hay un dueño registrado con el DNI " + dto.getDni();
        }
        Dueno dueno = new Dueno();
        copiarDatos(dto, dueno);
        duenoRepository.save(dueno);
        return null;
    }

    public String modificar(DuenoDTO dto) {
        Dueno dueno = duenoRepository.findById(dto.getId()).orElse(null);
        if (dueno == null) {
            return "No existe el dueño";
        }
        String error = validar(dto);
        if (error != null) {
            return error;
        }
        // El DNI no puede ser el de OTRO dueño.
        for (Dueno otro : duenoRepository.findByDni(dto.getDni())) {
            if (!otro.getId().equals(dto.getId())) {
                return "Ya hay otro dueño registrado con el DNI " + dto.getDni();
            }
        }
        copiarDatos(dto, dueno);
        duenoRepository.save(dueno);
        return null;
    }

    public String eliminar(Long id) {
        Dueno dueno = duenoRepository.findById(id).orElse(null);
        if (dueno == null) {
            return "No existe el dueño";
        }
        // Regla: no se elimina un dueño que tiene mascotas.
        if (!mascotaRepository.findByDuenoId(id).isEmpty()) {
            return "No se puede eliminar a " + dueno.getNombre() + " " + dueno.getApellido()
                    + " porque tiene mascotas registradas";
        }
        duenoRepository.delete(dueno);
        return null;
    }

    private String validar(DuenoDTO dto) {
        if (vacio(dto.getNombre()) || vacio(dto.getApellido())) {
            return "El nombre y el apellido son obligatorios";
        }
        if (vacio(dto.getDni()) || !esDniValido(dto.getDni())) {
            return "El DNI es obligatorio y debe tener 7 u 8 números, sin puntos";
        }
        if (vacio(dto.getTelefono()) || dto.getTelefono().length() < 8) {
            return "El teléfono es obligatorio (al menos 8 caracteres)";
        }
        if (!vacio(dto.getEmail()) && !dto.getEmail().contains("@")) {
            return "El email no tiene un formato válido";
        }
        return null;
    }

    private boolean esDniValido(String dni) {
        if (dni.length() < 7 || dni.length() > 8) {
            return false;
        }
        for (char c : dni.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    private boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void copiarDatos(DuenoDTO dto, Dueno dueno) {
        dueno.setNombre(dto.getNombre().trim());
        dueno.setApellido(dto.getApellido().trim());
        dueno.setDni(dto.getDni().trim());
        dueno.setTelefono(dto.getTelefono().trim());
        dueno.setEmail(dto.getEmail());
    }
}
