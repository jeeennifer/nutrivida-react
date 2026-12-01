package cl.nutrivida.reservas.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import cl.nutrivida.reservas.client.PlanesClient;
import cl.nutrivida.reservas.dto.CupoDTO;
import cl.nutrivida.reservas.dto.DetalleReservaDTO;
import cl.nutrivida.reservas.dto.PlanDTO;
import cl.nutrivida.reservas.dto.ReservaDTO;
import cl.nutrivida.reservas.exception.BadRequestException;
import cl.nutrivida.reservas.exception.ResourceNotFoundException;
import cl.nutrivida.reservas.model.DetalleReserva;
import cl.nutrivida.reservas.model.Reserva;
import cl.nutrivida.reservas.repository.ReservaRepository;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final PlanesClient planesClient;

    public ReservaService(ReservaRepository reservaRepository, PlanesClient planesClient) {
        this.reservaRepository = reservaRepository;
        this.planesClient = planesClient;
    }

    public List<Reserva> listar(String correo) {
        return correo == null
                ? reservaRepository.findAll()
                : reservaRepository.findByCorreoPacienteIgnoreCase(correo);
    }

    public Reserva buscarPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la reserva con ID " + id));
    }

    public Reserva crear(ReservaDTO dto) {
        validar(dto);

        List<CupoDTO> cupos = dto.getDetalle().stream()
                .map(d -> new CupoDTO(d.getPlanId(), d.getCantidad()))
                .toList();

        List<PlanDTO> planes = planesClient.descontar(cupos);

        try {
            return reservaRepository.save(armarReserva(dto, planes));
        } catch (RuntimeException ex) {
            // Los cupos ya se descontaron: se devuelven si no se pudo guardar
            planesClient.devolver(cupos);
            throw ex;
        }
    }

    private void validar(ReservaDTO dto) {
        // Se usa la hora de Chile, aunque el servidor tenga otra zona horaria
        if (dto.getFecha().isBefore(LocalDate.now(ZoneId.of("America/Santiago")))) {
            throw new BadRequestException("La fecha no puede ser anterior a hoy");
        }

        long distintos = dto.getDetalle().stream()
                .map(DetalleReservaDTO::getPlanId)
                .distinct()
                .count();

        if (distintos != dto.getDetalle().size()) {
            throw new BadRequestException("No se puede repetir un plan en la reserva");
        }
    }

    // El nombre y el precio vienen de planes-service, no del navegador
    private Reserva armarReserva(ReservaDTO dto, List<PlanDTO> planes) {
        Map<Long, PlanDTO> porId = planes.stream()
                .collect(Collectors.toMap(PlanDTO::getId, Function.identity()));

        Reserva reserva = dto.toModel();
        reserva.setCorreoPaciente(dto.getCorreoPaciente().toLowerCase());
        int total = 0;

        for (DetalleReservaDTO item : dto.getDetalle()) {
            PlanDTO plan = porId.get(item.getPlanId());
            reserva.getDetalle().add(new DetalleReserva(
                    plan.getId(), plan.getNombre(), plan.getPrecio(), item.getCantidad()));
            total += plan.getPrecio() * item.getCantidad();
        }

        reserva.setTotal(total);
        return reserva;
    }
}