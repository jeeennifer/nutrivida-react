package cl.nutrivida.usuarios.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import cl.nutrivida.usuarios.model.Usuario;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDTO {

    @NotBlank(message = "El RUN es obligatorio")
    @Pattern(regexp = "^\\d{7,8}[0-9Kk]$", message = "El RUN debe ir sin puntos ni guion")
    private String run;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(min = 2, max = 100, message = "Los apellidos deben tener entre 2 y 100 caracteres")
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio")
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
    @Pattern(regexp = "(?i)^[^\\s@]+@(duoc\\.cl|gmail\\.com)$",
            message = "El correo debe ser @duoc.cl o @gmail.com")
    private String correo;

    // Se recibe en las solicitudes, pero nunca se incluye en las respuestas.
    // Es opcional aquí porque al editar se puede conservar la anterior.
    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
    private String password;

    @NotBlank(message = "El tipo de usuario es obligatorio")
    @Pattern(regexp = "Administrador|Nutricionista|Paciente", message = "Tipo de usuario no válido")
    private String tipo;

    // El hash se asigna en el servicio, no aquí
    public Usuario toModel() {
        return new Usuario(run, nombre, apellidos, correo, null, tipo);
    }

    public static UsuarioDTO fromModel(Usuario u) {
        if (u == null) return null;
        return new UsuarioDTO(u.getRun(), u.getNombre(), u.getApellidos(),
                u.getCorreo(), null, u.getTipo());
    }
}