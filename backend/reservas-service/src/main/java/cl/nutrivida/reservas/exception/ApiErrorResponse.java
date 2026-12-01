package cl.nutrivida.reservas.exception;

import java.time.OffsetDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiErrorResponse {

    private OffsetDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    // Solo aparece en los errores de validación
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Map<String, String> campos;
}