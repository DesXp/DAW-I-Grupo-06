package pe.sefer.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.sefer.model.Cliente;
import pe.sefer.repository.ClienteRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteRepository repo;

    @GetMapping
    public List<Cliente> all() {
        return repo.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Cliente cliente) {
        String error = validarCliente(cliente);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("message", error));
        }
        cliente.setId(null);
        if (cliente.getActivo() == null) {
            cliente.setActivo(true);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(cliente));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Cliente cliente) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cliente no encontrado"));
        }
        String error = validarCliente(cliente);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("message", error));
        }
        cliente.setId(id);
        if (cliente.getActivo() == null) {
            cliente.setActivo(true);
        }
        return ResponseEntity.ok(repo.save(cliente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cliente no encontrado"));
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private String validarCliente(Cliente cliente) {
        if (cliente == null) return "Datos del cliente inválidos";
        if (cliente.getRazonSocial() == null || cliente.getRazonSocial().isBlank()) return "La razón social es obligatoria";
        if (cliente.getDireccion() == null || cliente.getDireccion().isBlank()) return "La dirección es obligatoria";
        if (cliente.getDistrito() == null || cliente.getDistrito().isBlank()) return "El distrito es obligatorio";
        return null;
    }
}
