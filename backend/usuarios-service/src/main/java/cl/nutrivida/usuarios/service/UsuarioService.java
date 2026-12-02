package cl.nutrivida.usuarios.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import cl.nutrivida.usuarios.exception.*;
import cl.nutrivida.usuarios.model.Usuario;
import cl.nutrivida.usuarios.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorRun(String run) {
        return usuarioRepository.findById(run.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario con RUN " + run));
    }

    public Usuario guardar(Usuario usuario, String password) {
        usuario.setRun(usuario.getRun().toUpperCase());
        usuario.setCorreo(usuario.getCorreo().toLowerCase());

        if (password == null || password.isBlank()) {
            throw new BadRequestException("La contraseña es obligatoria");
        }
        // Sin esta revisión, save() sobrescribiría al usuario que ya tiene ese RUN
        if (usuarioRepository.existsById(usuario.getRun())) {
            throw new DuplicateResourceException("Ya existe una cuenta con ese RUN");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(usuario.getCorreo())) {
            throw new DuplicateResourceException("Ya existe una cuenta con ese correo");
        }

        usuario.setPasswordHash(codificar(password));
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizar(String run, Usuario datos, String password) {
        Usuario existente = buscarPorRun(run);
        String correo = datos.getCorreo().toLowerCase();

        if (!existente.getCorreo().equalsIgnoreCase(correo)
                && usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new DuplicateResourceException("Ya existe una cuenta con ese correo");
        }

        // El RUN no se modifica
        existente.setNombre(datos.getNombre());
        existente.setApellidos(datos.getApellidos());
        existente.setCorreo(correo);
        existente.setTipo(datos.getTipo());

        // Si no se envía contraseña, se conserva la anterior
        if (password != null && !password.isBlank()) {
            existente.setPasswordHash(codificar(password));
        }

        return usuarioRepository.save(existente);
    }

    public void eliminar(String run) {
        usuarioRepository.delete(buscarPorRun(run));
    }

    public Usuario iniciarSesion(String correo, String password) {
        return usuarioRepository.findByCorreoIgnoreCase(correo.trim())
                .filter(u -> passwordEncoder.matches(password, u.getPasswordHash()))
                .orElseThrow(CredencialesInvalidasException::new);
    }

    private String codificar(String password) {
        // BCrypt admite hasta 72 bytes; las tildes y la ñ ocupan más de uno
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("La contraseña es demasiado larga");
        }
        return passwordEncoder.encode(password);
    }
}