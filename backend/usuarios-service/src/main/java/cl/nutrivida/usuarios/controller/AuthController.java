package cl.nutrivida.usuarios.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.nutrivida.usuarios.dto.LoginDTO;
import cl.nutrivida.usuarios.dto.UsuarioDTO;
import cl.nutrivida.usuarios.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Comprueba las credenciales y devuelve el usuario. No genera un token.
    @PostMapping("/login")
    public ResponseEntity<UsuarioDTO> login(@Valid @RequestBody LoginDTO dto) {
        return ResponseEntity.ok(UsuarioDTO.fromModel(
                usuarioService.iniciarSesion(dto.getCorreo(), dto.getPassword())));
    }
}