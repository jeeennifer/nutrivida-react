package cl.nutrivida.reservas.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import cl.nutrivida.reservas.model.Reserva;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservaDTO {

    private Long id;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
    private String correoPaciente;

    // Que no sea una fecha pasada se comprobará en el servicio, con la hora de Chile
    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotBlank(message = "El horario es obligatorio")
    @Pattern(regexp = "09:00|10:00|11:00|12:00|15:00|16:00|17:00",
            message = "Horario no válido")
    private String hora;

    // Solo para las respuestas: lo calcula el backend
    private Integer total;

    @NotEmpty(message = "La reserva debe tener al menos un plan")
    private List<@NotNull @Valid DetalleReservaDTO> detalle;

    // El total y el detalle se completan en el servicio con datos de planes-service
    public Reserva toModel() {
        return new Reserva(null, correoPaciente, fecha, hora, 0, new ArrayList<>());
    }

    public static ReservaDTO fromModel(Reserva r) {
        if (r == null) return null;
        return new ReservaDTO(r.getId(), r.getCorreoPaciente(), r.getFecha(),
                r.getHora(), r.getTotal(),
                r.getDetalle().stream().map(DetalleReservaDTO::fromModel).toList());
    }
}