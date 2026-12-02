package cl.nutrivida.usuarios.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.nutrivida.usuarios.exception.CredencialesInvalidasException;
import cl.nutrivida.usuarios.model.Usuario;
import cl.nutrivida.usuarios.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    // Se usa el cifrado real para comprobar las contraseñas
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private UsuarioService usuarioService;

    @BeforeEach
    void preparar() {
        usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
    }

    private Usuario usuarioDePrueba(String passwordHash) {
        return new Usuario("112223334", "Paciente", "Prueba",
                "paciente@duoc.cl", passwordHash, "Paciente");
    }

    @Test
    void guardaLaContrasenaCifrada() {
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(llamada -> llamada.getArgument(0));

        Usuario guardado = usuarioService.guardar(usuarioDePrueba(null), "clave123");

        assertNotEquals("clave123", guardado.getPasswordHash());
        assertTrue(passwordEncoder.matches("clave123", guardado.getPasswordHash()));
    }

    @Test
    void iniciaSesionConLaContrasenaCorrecta() {
        Usuario usuario = usuarioDePrueba(passwordEncoder.encode("clave123"));
        when(usuarioRepository.findByCorreoIgnoreCase("paciente@duoc.cl"))
                .thenReturn(Optional.of(usuario));

        assertSame(usuario, usuarioService.iniciarSesion("paciente@duoc.cl", "clave123"));
    }

    @Test
    void rechazaUnaContrasenaIncorrecta() {
        Usuario usuario = usuarioDePrueba(passwordEncoder.encode("clave123"));
        when(usuarioRepository.findByCorreoIgnoreCase("paciente@duoc.cl"))
                .thenReturn(Optional.of(usuario));

        assertThrows(CredencialesInvalidasException.class,
                () -> usuarioService.iniciarSesion("paciente@duoc.cl", "otraClave"));
    }
}