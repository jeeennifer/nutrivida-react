package cl.nutrivida.reservas.dto;

import cl.nutrivida.reservas.model.DetalleReserva;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleReservaDTO {

    @NotNull(message = "El plan es obligatorio")
    private Long planId;

    // Solo para las respuestas: lo completa el backend
    private String nombre;

    // Solo para las respuestas: lo completa el backend
    private Integer precio;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    public static DetalleReservaDTO fromModel(DetalleReserva d) {
        if (d == null) return null;
        return new DetalleReservaDTO(d.getPlanId(), d.getNombre(),
                d.getPrecio(), d.getCantidad());
    }
}