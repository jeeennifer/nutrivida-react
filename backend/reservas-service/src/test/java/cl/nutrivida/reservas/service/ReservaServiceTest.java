package cl.nutrivida.reservas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.nutrivida.reservas.client.PlanesClient;
import cl.nutrivida.reservas.dto.CupoDTO;
import cl.nutrivida.reservas.dto.DetalleReservaDTO;
import cl.nutrivida.reservas.dto.PlanDTO;
import cl.nutrivida.reservas.dto.ReservaDTO;
import cl.nutrivida.reservas.exception.BadRequestException;
import cl.nutrivida.reservas.exception.SinCuposException;
import cl.nutrivida.reservas.model.Reserva;
import cl.nutrivida.reservas.repository.ReservaRepository;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private PlanesClient planesClient;

    @InjectMocks
    private ReservaService reservaService;

    private final LocalDate hoy = LocalDate.now(ZoneId.of("America/Santiago"));

    // Los cupos que corresponden a la reserva de prueba
    private final List<CupoDTO> cupos = List.of(new CupoDTO(1L, 2));

    private ReservaDTO reservaPara(LocalDate fecha) {
        return ReservaDTO.builder()
                .correoPaciente("Paciente@duoc.cl")
                .fecha(fecha)
                .hora("10:00")
                .detalle(List.of(new DetalleReservaDTO(1L, null, null, 2)))
                .build();
    }

    @Test
    void creaLaReservaYCalculaElTotal() {
        when(planesClient.descontar(cupos))
                .thenReturn(List.of(new PlanDTO(1L, "Consulta", 25000)));
        when(reservaRepository.save(any(Reserva.class)))
                .thenAnswer(llamada -> llamada.getArgument(0));

        Reserva reserva = reservaService.crear(reservaPara(hoy.plusDays(1)));

        assertEquals(50000, reserva.getTotal());
        assertEquals("paciente@duoc.cl", reserva.getCorreoPaciente());
        assertEquals("Consulta", reserva.getDetalle().get(0).getNombre());
        verify(reservaRepository).save(reserva);
    }

    @Test
    void rechazaUnaFechaPasada() {
        ReservaDTO dto = reservaPara(hoy.minusDays(1));

        assertThrows(BadRequestException.class, () -> reservaService.crear(dto));

        // No debe descontar cupos ni guardar
        verifyNoInteractions(planesClient, reservaRepository);
    }

    @Test
    void noGuardaSiNoHayCupos() {
        when(planesClient.descontar(cupos))
                .thenThrow(new SinCuposException("No hay cupos suficientes"));
        ReservaDTO dto = reservaPara(hoy.plusDays(1));

        assertThrows(SinCuposException.class, () -> reservaService.crear(dto));

        verifyNoInteractions(reservaRepository);
    }

    @Test
    void devuelveLosCuposSiFallaElGuardado() {
        when(planesClient.descontar(cupos))
                .thenReturn(List.of(new PlanDTO(1L, "Consulta", 25000)));
        when(reservaRepository.save(any(Reserva.class)))
                .thenThrow(new RuntimeException("Error al guardar"));
        ReservaDTO dto = reservaPara(hoy.plusDays(1));

        assertThrows(RuntimeException.class, () -> reservaService.crear(dto));

        verify(planesClient).devolver(cupos);
    }
}