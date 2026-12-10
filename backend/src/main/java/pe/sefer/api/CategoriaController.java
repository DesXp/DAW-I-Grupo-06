package pe.sefer.api;
import pe.sefer.model.Categoria; import pe.sefer.repository.CategoriaRepository;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/categorias")
public class CategoriaController {
 private final CategoriaRepository repo; public CategoriaController(CategoriaRepository r){repo=r;}
 @GetMapping public List<Categoria> all(){return repo.findAll();}
 @PostMapping public Categoria create(@RequestBody Categoria x){x.setId(null);return repo.save(x);}
 @PutMapping("/{id}") public Categoria update(@PathVariable Long id,@RequestBody Categoria x){x.setId(id);return repo.save(x);}
 @DeleteMapping("/{id}") public void delete(@PathVariable Long id){repo.deleteById(id);}
}
