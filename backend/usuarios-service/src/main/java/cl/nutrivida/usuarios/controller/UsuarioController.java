package cl.nutrivida.usuarios.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.nutrivida.usuarios.dto.UsuarioDTO;
import cl.nutrivida.usuarios.model.Usuario;
import cl.nutrivida.usuarios.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listar() {
        List<UsuarioDTO> usuarios = usuarioService.listar().stream()
                .map(UsuarioDTO::fromModel)
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{run}")
    public ResponseEntity<UsuarioDTO> obtenerPorRun(@PathVariable String run) {
        return ResponseEntity.ok(UsuarioDTO.fromModel(usuarioService.buscarPorRun(run)));
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> crear(@Valid @RequestBody UsuarioDTO dto) {
        Usuario nuevo = usuarioService.guardar(dto.toModel(), dto.getPassword());
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioDTO.fromModel(nuevo));
    }

    @PutMapping("/{run}")
    public ResponseEntity<UsuarioDTO> actualizar(@PathVariable String run,
            @Valid @RequestBody UsuarioDTO dto) {
        Usuario actualizado = usuarioService.actualizar(run, dto.toModel(), dto.getPassword());
        return ResponseEntity.ok(UsuarioDTO.fromModel(actualizado));
    }

    @DeleteMapping("/{run}")
    public ResponseEntity<Void> eliminar(@PathVariable String run) {
        usuarioService.eliminar(run);
        return ResponseEntity.noContent().build();
    }
}