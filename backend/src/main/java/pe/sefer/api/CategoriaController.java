package pe.sefer.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.sefer.model.Categoria;
import pe.sefer.repository.CategoriaRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaRepository repo;

    @GetMapping
    public List<Categoria> all() {
        return repo.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Categoria categoria) {
        if (categoria == null || categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "El nombre de la categoría es obligatorio"));
        }
        String nombre = categoria.getNombre().trim();
        if (repo.existsByNombreIgnoreCase(nombre)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Ya existe una categoría con ese nombre"));
        }
        categoria.setId(null);
        categoria.setNombre(nombre);
        if (categoria.getActivo() == null) {
            categoria.setActivo(true);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(categoria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Categoria categoria) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Categoría no encontrada"));
        }
        if (categoria == null || categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "El nombre de la categoría es obligatorio"));
        }
        String nombre = categoria.getNombre().trim();
        if (repo.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Ya existe otra categoría con ese nombre"));
        }
        categoria.setId(id);
        categoria.setNombre(nombre);
        if (categoria.getActivo() == null) {
            categoria.setActivo(true);
        }
        return ResponseEntity.ok(repo.save(categoria));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Categoría no encontrada"));
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
