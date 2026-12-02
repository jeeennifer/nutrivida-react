package cl.nutrivida.planes.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.nutrivida.planes.exception.ResourceNotFoundException;
import cl.nutrivida.planes.model.Plan;
import cl.nutrivida.planes.repository.PlanRepository;

@Service
public class PlanService {

    private final PlanRepository planRepository;

    public PlanService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    public List<Plan> listar() {
        return planRepository.findAll();
    }

    public Plan buscarPorId(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el plan con ID " + id));
    }

    public Plan guardar(Plan plan) {
        plan.setId(null);
        return planRepository.save(plan);
    }

    public Plan actualizar(Long id, Plan datos) {
        Plan existente = buscarPorId(id);
        existente.setEtiqueta(datos.getEtiqueta());
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setDescripcionLarga(datos.getDescripcionLarga());
        existente.setIncluye(datos.getIncluye());
        existente.setPrecio(datos.getPrecio());
        existente.setStock(datos.getStock());
        // Si no se envía imagen, se conserva la anterior
        if (datos.getImagen() != null) {
            existente.setImagen(datos.getImagen());
        }
        return planRepository.save(existente);
    }

    public void eliminar(Long id) {
        planRepository.delete(buscarPorId(id));
    }
}