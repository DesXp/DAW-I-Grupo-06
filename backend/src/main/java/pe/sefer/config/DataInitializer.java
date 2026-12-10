package pe.sefer.config;
import pe.sefer.model.Usuario; import pe.sefer.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class DataInitializer {
 @Bean CommandLineRunner init(UsuarioRepository repo,PasswordEncoder encoder){
  return args->{ if(repo.findByUsername("admin").isEmpty()){
   Usuario u=new Usuario();u.setUsername("admin");u.setPasswordHash(encoder.encode("Sefer2026*"));
   u.setNombreCompleto("Administrador SEFER");u.setRol("ADMIN");u.setActivo(true);repo.save(u);
  }};
 }
}
