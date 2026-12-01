package cl.nutrivida.planes.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuposDTO {

    @NotEmpty(message = "Debe indicar al menos un plan")
    private List<@NotNull @Valid CupoDTO> planes;
}