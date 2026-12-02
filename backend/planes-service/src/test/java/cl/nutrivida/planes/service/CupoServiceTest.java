package cl.nutrivida.planes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.nutrivida.planes.dto.CupoDTO;
import cl.nutrivida.planes.dto.PlanDTO;
import cl.nutrivida.planes.exception.SinCuposException;
import cl.nutrivida.planes.model.Plan;
import cl.nutrivida.planes.repository.PlanRepository;

@ExtendWith(MockitoExtension.class)
class CupoServiceTest {

    @Mock
    private PlanRepository planRepository;

    @Mock
    private PlanService planService;

    @InjectMocks
    private CupoService cupoService;

    private final Plan plan = new Plan(1L, "Deportiva", "Consulta", null, null,
            List.of(), 25000, 8, null);

    @Test
    void descuentaSiHayCupos() {
        when(planRepository.descontarStock(1L, 2)).thenReturn(1);
        when(planService.buscarPorId(1L)).thenReturn(plan);

        List<PlanDTO> planes = cupoService.descontar(List.of(new CupoDTO(1L, 2)));

        assertEquals("Consulta", planes.get(0).getNombre());
        verify(planRepository).descontarStock(1L, 2);
    }

    @Test
    void lanzaErrorSiNoHayCupos() {
        // 0 filas actualizadas significa que no alcanzaron los cupos
        when(planRepository.descontarStock(1L, 99)).thenReturn(0);
        when(planService.buscarPorId(1L)).thenReturn(plan);
        List<CupoDTO> cupos = List.of(new CupoDTO(1L, 99));

        assertThrows(SinCuposException.class, () -> cupoService.descontar(cupos));
    }
}