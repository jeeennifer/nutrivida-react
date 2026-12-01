package cl.nutrivida.reservas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CupoDTO {

    private Long planId;
    private Integer cantidad;
}