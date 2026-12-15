package pe.sefer.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.sefer.model.Movil;
import pe.sefer.repository.DespachoRepository;
import pe.sefer.repository.MovilRepository;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/moviles")
@RequiredArgsConstructor
public class MovilController {

    private static final List<String> ESTADOS_VALIDOS = List.of("DISPONIBLE", "ASIGNADO", "MANTENIMIENTO");

    private final MovilRepository repo;
    private final DespachoRepository despachos;

    @GetMapping
    public List<Movil> all() {
        return repo.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Movil movil) {
        if (movil.getPlaca() == null || movil.getPlaca().isBlank()
                || movil.getDescripcion() == null || movil.getDescripcion().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "La placa y descripción son obligatorias"));
        }

        String placa = movil.getPlaca().trim();
        if (repo.existsByPlacaIgnoreCase(placa)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Ya existe un móvil con esa placa"));
        }

        String estado = (movil.getEstado() == null || movil.getEstado().isBlank())
                ? "DISPONIBLE"
                : movil.getEstado().trim().toUpperCase(Locale.ROOT);
        if (!ESTADOS_VALIDOS.contains(estado)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Estado de móvil no válido"));
        }

        movil.setId(null);
        movil.setPlaca(placa);
        movil.setEstado(estado);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(movil));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Movil movil) {
        Movil actual = repo.findById(id).orElse(null);
        if (actual == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Móvil no encontrado"));
        }

        if (movil.getPlaca() == null || movil.getPlaca().isBlank()
                || movil.getDescripcion() == null || movil.getDescripcion().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "La placa y descripción son obligatorias"));
        }

        String placa = movil.getPlaca().trim();
        if (repo.existsByPlacaIgnoreCaseAndIdNot(placa, id)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Ya existe otro móvil con esa placa"));
        }

        String estado = (movil.getEstado() == null || movil.getEstado().isBlank())
                ? actual.getEstado()
                : movil.getEstado().trim().toUpperCase(Locale.ROOT);
        if (!ESTADOS_VALIDOS.contains(estado)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Estado de móvil no válido"));
        }

        boolean tieneDespachoActivo = despachos.existsByMovilIdAndEstadoIn(id, List.of("PENDIENTE", "EN_RUTA"));
        if (tieneDespachoActivo && !"ASIGNADO".equals(estado)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "No se puede cambiar el estado porque el móvil tiene un despacho activo"));
        }

        movil.setId(id);
        movil.setPlaca(placa);
        movil.setEstado(estado);
        return ResponseEntity.ok(repo.save(movil));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Móvil no encontrado"));
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
