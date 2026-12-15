package pe.sefer.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.sefer.config.JwtService;
import pe.sefer.repository.UsuarioRepository;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        var usuario = usuarios.findByUsername(req.username().trim()).orElse(null);

        if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())
                || !encoder.matches(req.password(), usuario.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Usuario o contraseña incorrectos"));
        }

        String token = jwt.generate(usuario.getUsername());
        return ResponseEntity.ok(Map.of(
                "token", token,
                "username", usuario.getUsername(),
                "nombre", usuario.getNombreCompleto(),
                "rol", usuario.getRol()
        ));
    }

    public record LoginRequest(
            @NotBlank(message = "Debe ingresar el usuario") String username,
            @NotBlank(message = "Debe ingresar la contraseña") String password
    ) {}
}
