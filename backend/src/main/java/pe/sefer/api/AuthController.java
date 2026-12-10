package pe.sefer.api;
import pe.sefer.config.JwtService; import pe.sefer.repository.UsuarioRepository;
import org.springframework.http.*; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UsuarioRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UsuarioRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 @PostMapping("/login") public ResponseEntity<?> login(@RequestBody LoginRequest req){
  var user=users.findByUsername(req.username()).orElse(null);
  if(user==null || !Boolean.TRUE.equals(user.getActivo()) || !encoder.matches(req.password(),user.getPasswordHash()))
   return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message","Usuario o contraseña incorrectos"));
  return ResponseEntity.ok(Map.of("token",jwt.generate(user.getUsername()),"username",user.getUsername(),"nombre",user.getNombreCompleto(),"rol",user.getRol()));
 }
 public record LoginRequest(String username,String password){}
}
