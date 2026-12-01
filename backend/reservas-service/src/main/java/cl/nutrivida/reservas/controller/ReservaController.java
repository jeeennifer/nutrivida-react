package cl.nutrivida.reservas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.nutrivida.reservas.dto.ReservaDTO;
import cl.nutrivida.reservas.model.Reserva;
import cl.nutrivida.reservas.service.ReservaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public ResponseEntity<List<ReservaDTO>> listar(@RequestParam(required = false) String correo) {
        List<ReservaDTO> reservas = reservaService.listar(correo).stream()
                .map(ReservaDTO::fromModel)
                .toList();
        return ResponseEntity.ok(reservas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ReservaDTO.fromModel(reservaService.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<ReservaDTO> crear(@Valid @RequestBody ReservaDTO dto) {
        Reserva nueva = reservaService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservaDTO.fromModel(nueva));
    }
}