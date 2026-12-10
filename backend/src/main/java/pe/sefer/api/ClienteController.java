package pe.sefer.api;
import pe.sefer.model.Cliente; import pe.sefer.repository.ClienteRepository;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/clientes")
public class ClienteController {
 private final ClienteRepository repo; public ClienteController(ClienteRepository r){repo=r;}
 @GetMapping public List<Cliente> all(){return repo.findAll();}
 @PostMapping public ResponseEntity<Cliente> create(@RequestBody Cliente x){x.setId(null);return ResponseEntity.status(201).body(repo.save(x));}
 @PutMapping("/{id}") public ResponseEntity<Cliente> update(@PathVariable Long id,@RequestBody Cliente x){if(!repo.existsById(id))return ResponseEntity.notFound().build();x.setId(id);return ResponseEntity.ok(repo.save(x));}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.noContent().build();}
}
