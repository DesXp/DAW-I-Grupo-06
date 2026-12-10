package pe.sefer.api;
import pe.sefer.model.Movil; import pe.sefer.repository.MovilRepository; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/moviles") public class MovilController {
 private final MovilRepository repo; public MovilController(MovilRepository r){repo=r;}
 @GetMapping public List<Movil> all(){return repo.findAll();}
 @PostMapping public ResponseEntity<?> create(@RequestBody Movil m){m.setId(null);if(m.getEstado()==null||m.getEstado().isBlank())m.setEstado("DISPONIBLE");return ResponseEntity.status(201).body(repo.save(m));}
 @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable Long id,@RequestBody Movil m){if(!repo.existsById(id))return ResponseEntity.notFound().build();m.setId(id);return ResponseEntity.ok(repo.save(m));}
 @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.noContent().build();}
}
