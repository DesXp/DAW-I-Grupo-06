package pe.sefer.api;
import pe.sefer.model.Producto; import pe.sefer.repository.ProductoRepository; import pe.sefer.repository.CategoriaRepository;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/productos")
public class ProductoController {
 private final ProductoRepository repo; private final CategoriaRepository categorias;
 public ProductoController(ProductoRepository r,CategoriaRepository c){repo=r;categorias=c;}
 @GetMapping public List<Producto> all(){return repo.findAll();}
 @GetMapping("/alertas") public List<Producto> alerts(){return repo.findAll().stream().filter(p->p.getStock()!=null && p.getStockMinimo()!=null && p.getStock()<=p.getStockMinimo()).toList();}
 @PostMapping public ResponseEntity<?> create(@RequestBody Producto x){
  if(x.getId()!=null)x.setId(null);
  if(repo.existsByCodigo(x.getCodigo()))return ResponseEntity.badRequest().body(Map.of("message","El código ya existe"));
  return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(x));
 }
 @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable Long id,@RequestBody Producto x){
  if(!repo.existsById(id))return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message","Producto no encontrado")); x.setId(id);return ResponseEntity.ok(repo.save(x));
 }
 @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id){
  if(!repo.existsById(id))return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message","Producto no encontrado")); repo.deleteById(id);return ResponseEntity.noContent().build();
 }
}
