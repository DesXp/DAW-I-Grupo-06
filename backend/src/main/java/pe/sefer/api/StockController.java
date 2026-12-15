package pe.sefer.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import pe.sefer.model.MovimientoStock;
import pe.sefer.model.Producto;
import pe.sefer.repository.MovimientoStockRepository;
import pe.sefer.repository.ProductoRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final ProductoRepository productos;
    private final MovimientoStockRepository movimientos;

    @GetMapping("/movimientos")
    public List<Map<String, Object>> all() {
        return movimientos.findAll().stream()
                .sorted(Comparator.comparing(MovimientoStock::getFecha).reversed())
                .map(mov -> Map.<String, Object>of(
                        "id", mov.getId(),
                        "producto", mov.getProducto().getNombre(),
                        "codigo", mov.getProducto().getCodigo(),
                        "tipo", mov.getTipo(),
                        "cantidad", mov.getCantidad(),
                        "motivo", mov.getMotivo(),
                        "fecha", mov.getFecha()
                ))
                .toList();
    }

    public record Nuevo(Long productoId, String tipo, Integer cantidad, String motivo) {}

    @PostMapping("/movimientos")
    @Transactional
    public ResponseEntity<?> add(@RequestBody Nuevo req) {
        if (req == null || req.productoId() == null || req.cantidad() == null || req.cantidad() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("message", "Producto o cantidad inválidos"));
        }

        String motivo = req.motivo() == null ? "" : req.motivo().trim();
        if (motivo.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Debe ingresar el motivo del movimiento"));
        }

        Producto producto = productos.findById(req.productoId()).orElse(null);
        if (producto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Producto no encontrado"));
        }

        String tipo = req.tipo() == null ? "" : req.tipo().trim().toUpperCase(Locale.ROOT);
        if (!List.of("ENTRADA", "SALIDA", "AJUSTE").contains(tipo)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tipo de movimiento inválido"));
        }

        int stockActual = producto.getStock() == null ? 0 : producto.getStock();
        int nuevoStock = tipo.equals("ENTRADA")
                ? stockActual + req.cantidad()
                : tipo.equals("SALIDA")
                ? stockActual - req.cantidad()
                : req.cantidad();

        if (nuevoStock < 0) {
            return ResponseEntity.badRequest().body(Map.of("message", "No hay stock suficiente"));
        }

        producto.setStock(nuevoStock);
        productos.save(producto);

        MovimientoStock mov = new MovimientoStock();
        mov.setProducto(producto);
        mov.setTipo(tipo);
        mov.setCantidad(req.cantidad());
        mov.setMotivo(motivo);
        movimientos.save(mov);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("stockActualizado", nuevoStock));
    }
}
