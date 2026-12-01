package cl.nutrivida.reservas.client;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import cl.nutrivida.reservas.dto.CupoDTO;
import cl.nutrivida.reservas.dto.PlanDTO;
import cl.nutrivida.reservas.exception.PlanesNoDisponibleException;
import cl.nutrivida.reservas.exception.ResourceNotFoundException;
import cl.nutrivida.reservas.exception.SinCuposException;

@Component
public class PlanesClient {

    private final RestClient restClient;

    public PlanesClient(@Value("${app.planes.url}") String url) {
        // Tiempos máximos, para no quedarse esperando si planes-service no responde
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }

    public List<PlanDTO> descontar(List<CupoDTO> cupos) {
        try {
            return restClient.post()
                    .uri("/planes/cupos/descontar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("planes", cupos))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PlanDTO>>() {});
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Uno de los planes ya no está disponible");
        } catch (HttpClientErrorException.Conflict ex) {
            throw new SinCuposException("No hay cupos suficientes. Revisa Mis Horas.");
        } catch (RestClientException ex) {
            throw new PlanesNoDisponibleException("No se pudo comunicar con el servicio de planes");
        }
    }

    public void devolver(List<CupoDTO> cupos) {
        try {
            restClient.post()
                    .uri("/planes/cupos/devolver")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("planes", cupos))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new PlanesNoDisponibleException("No se pudieron devolver los cupos");
        }
    }
}