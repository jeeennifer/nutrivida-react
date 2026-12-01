package cl.nutrivida.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

@Data
public class LoginDTO {

    @NotBlank(message = "El correo es obligatorio")
    private String correo;

    @ToString.Exclude
    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}