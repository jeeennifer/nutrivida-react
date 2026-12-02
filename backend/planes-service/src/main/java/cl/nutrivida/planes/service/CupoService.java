package cl.nutrivida.planes.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.nutrivida.planes.dto.CupoDTO;
import cl.nutrivida.planes.dto.PlanDTO;
import cl.nutrivida.planes.exception.SinCuposException;
import cl.nutrivida.planes.repository.PlanRepository;

@Service
public class CupoService {

    private final PlanRepository planRepository;
    private final PlanService planService;

    public CupoService(PlanRepository planRepository, PlanService planService) {
        this.planRepository = planRepository;
        this.planService = planService;
    }

    @Transactional
    public List<PlanDTO> descontar(List<CupoDTO> cupos) {
        List<PlanDTO> planes = new ArrayList<>();

        for (CupoDTO cupo : ordenar(cupos)) {
            int actualizados = planRepository.descontarStock(cupo.getPlanId(), cupo.getCantidad());

            // Si el plan no existe, buscarPorId responde 404
            PlanDTO plan = PlanDTO.fromModel(planService.buscarPorId(cupo.getPlanId()));

            if (actualizados == 0) {
                throw new SinCuposException("No hay cupos suficientes para " + plan.getNombre());
            }

            planes.add(plan);
        }

        return planes;
    }

    @Transactional
    public void devolver(List<CupoDTO> cupos) {
        for (CupoDTO cupo : ordenar(cupos)) {
            // Si el plan ya fue eliminado, no hay cupos que devolver
            planRepository.devolverStock(cupo.getPlanId(), cupo.getCantidad());
        }
    }

    // Mismo orden en todas las reservas, para reducir bloqueos cruzados
    private List<CupoDTO> ordenar(List<CupoDTO> cupos) {
        return cupos.stream()
                .sorted(Comparator.comparing(CupoDTO::getPlanId))
                .toList();
    }
}