package cl.nutrivida.planes.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.nutrivida.planes.dto.CuposDTO;
import cl.nutrivida.planes.dto.PlanDTO;
import cl.nutrivida.planes.service.CupoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/planes/cupos")
public class CupoController {

    private final CupoService cupoService;

    public CupoController(CupoService cupoService) {
        this.cupoService = cupoService;
    }

    @PostMapping("/descontar")
    public ResponseEntity<List<PlanDTO>> descontar(@Valid @RequestBody CuposDTO dto) {
        return ResponseEntity.ok(cupoService.descontar(dto.getPlanes()));
    }

    @PostMapping("/devolver")
    public ResponseEntity<Void> devolver(@Valid @RequestBody CuposDTO dto) {
        cupoService.devolver(dto.getPlanes());
        return ResponseEntity.noContent().build();
    }
}