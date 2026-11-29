package cl.nutrivida.planes.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.nutrivida.planes.dto.PlanDTO;
import cl.nutrivida.planes.model.Plan;
import cl.nutrivida.planes.service.PlanService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/planes")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public ResponseEntity<List<PlanDTO>> listar() {
        List<PlanDTO> planes = planService.listar().stream()
                .map(PlanDTO::fromModel)
                .toList();
        return ResponseEntity.ok(planes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(PlanDTO.fromModel(planService.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<PlanDTO> crear(@Valid @RequestBody PlanDTO dto) {
        Plan nuevo = planService.guardar(dto.toModel());
        return ResponseEntity.status(HttpStatus.CREATED).body(PlanDTO.fromModel(nuevo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlanDTO> actualizar(@PathVariable Long id, @Valid @RequestBody PlanDTO dto) {
        Plan actualizado = planService.actualizar(id, dto.toModel());
        return ResponseEntity.ok(PlanDTO.fromModel(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        planService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}