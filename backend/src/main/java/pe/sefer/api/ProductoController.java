package pe.sefer.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.sefer.model.Producto;
import pe.sefer.repository.CategoriaRepository;
import pe.sefer.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoRepository repo;
    private final CategoriaRepository categorias;

    @GetMapping
    public List<Producto> all() {
        return repo.findAll();
    }

    @GetMapping("/alertas")
    public List<Producto> alerts() {
        return repo.listarAlertasStock();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Producto producto) {
        String error = validarProducto(producto);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("message", error));
        }
        String codigo = producto.getCodigo().trim();
        if (repo.existsByCodigo(codigo)) {
            return ResponseEntity.badRequest().body(Map.of("message", "El código ya existe"));
        }
        producto.setId(null);
        producto.setCodigo(codigo);
        if (producto.getActivo() == null) {
            producto.setActivo(true);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(producto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Producto producto) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Producto no encontrado"));
        }
        String error = validarProducto(producto);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("message", error));
        }
        String codigo = producto.getCodigo().trim();
        if (repo.existsByCodigoAndIdNot(codigo, id)) {
            return ResponseEntity.badRequest().body(Map.of("message", "El código ya existe en otro producto"));
        }
        producto.setId(id);
        producto.setCodigo(codigo);
        if (producto.getActivo() == null) {
            producto.setActivo(true);
        }
        return ResponseEntity.ok(repo.save(producto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Producto no encontrado"));
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private String validarProducto(Producto producto) {
        if (producto == null) return "Datos del producto inválidos";
        if (producto.getCodigo() == null || producto.getCodigo().isBlank()) return "El código es obligatorio";
        if (producto.getNombre() == null || producto.getNombre().isBlank()) return "El nombre es obligatorio";
        if (producto.getMarca() == null || producto.getMarca().isBlank()) return "La marca es obligatoria";
        if (producto.getPresentacion() == null || producto.getPresentacion().isBlank()) return "La presentación es obligatoria";
        if (producto.getPrecioCompra() == null || producto.getPrecioCompra().compareTo(BigDecimal.ZERO) < 0) {
            return "El precio de compra no puede ser negativo";
        }
        if (producto.getPrecioVenta() == null || producto.getPrecioVenta().compareTo(BigDecimal.ZERO) < 0) {
            return "El precio de venta no puede ser negativo";
        }
        if (producto.getStock() == null || producto.getStock() < 0) return "El stock no puede ser negativo";
        if (producto.getStockMinimo() == null || producto.getStockMinimo() < 0) return "El stock mínimo no puede ser negativo";
        if (producto.getCategoria() == null || producto.getCategoria().getId() == null
                || !categorias.existsById(producto.getCategoria().getId())) {
            return "Debe seleccionar una categoría válida";
        }
        return null;
    }
}
