package cl.nutrivida.planes.dto;

import java.util.ArrayList;
import java.util.List;

import cl.nutrivida.planes.model.Plan;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanDTO {

    private Long id;

    @NotBlank(message = "La categoría es obligatoria")
    @Size(min = 2, max = 50, message = "La categoría debe tener entre 2 y 50 caracteres")
    private String etiqueta;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;

    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    private String descripcion;

    @Size(max = 500, message = "La descripción larga no puede superar los 500 caracteres")
    private String descripcionLarga;

    private List<@NotBlank @Size(max = 150) String> incluye;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    private Integer precio;

    @NotNull(message = "Los cupos son obligatorios")
    @Min(value = 0, message = "Los cupos no pueden ser negativos")
    private Integer stock;

    @Size(max = 255, message = "La ruta de la imagen no puede superar los 255 caracteres")
    private String imagen;

    public Plan toModel() {
        return new Plan(id, etiqueta, nombre, descripcion, descripcionLarga,
                incluye != null ? new ArrayList<>(incluye) : new ArrayList<>(),
                precio, stock, imagen);
    }

    public static PlanDTO fromModel(Plan p) {
        if (p == null) return null;
        return new PlanDTO(p.getId(), p.getEtiqueta(), p.getNombre(), p.getDescripcion(),
                p.getDescripcionLarga(), new ArrayList<>(p.getIncluye()),
                p.getPrecio(), p.getStock(), p.getImagen());
    }
}