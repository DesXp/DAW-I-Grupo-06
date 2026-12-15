package pe.sefer.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import pe.sefer.model.Despacho;
import pe.sefer.model.Movil;
import pe.sefer.model.Pedido;
import pe.sefer.repository.DespachoRepository;
import pe.sefer.repository.MovilRepository;
import pe.sefer.repository.PedidoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/despachos")
@RequiredArgsConstructor
public class DespachoController {

    private static final List<String> ESTADOS_ACTIVOS = List.of("PENDIENTE", "EN_RUTA");

    private final DespachoRepository repo;
    private final PedidoRepository pedidos;
    private final MovilRepository moviles;

    @GetMapping
    public List<ApiDtos.DespachoDto> all() {
        return repo.findAll().stream().map(ApiDtos::despacho).toList();
    }

    public record Crear(Long pedidoId, Long movilId, String observacion) {}

    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@RequestBody Crear req) {
        if (req == null || req.pedidoId() == null || req.movilId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Selecciona un pedido y un móvil válidos"));
        }

        Pedido pedido = pedidos.findById(req.pedidoId()).orElse(null);
        Movil movil = moviles.findById(req.movilId()).orElse(null);
        if (pedido == null || movil == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Selecciona un pedido y un móvil válidos"));
        }

        if (!List.of("REGISTRADO", "PENDIENTE_DESPACHO").contains(pedido.getEstado())
                || repo.existsByPedidoIdAndEstadoIn(pedido.getId(), ESTADOS_ACTIVOS)) {
            return ResponseEntity.badRequest().body(Map.of("message", "El pedido ya tiene un despacho activo o no está disponible"));
        }

        if (!"DISPONIBLE".equals(movil.getEstado())
                || repo.existsByMovilIdAndEstadoIn(movil.getId(), ESTADOS_ACTIVOS)) {
            return ResponseEntity.badRequest().body(Map.of("message", "El móvil no está disponible"));
        }

        Despacho despacho = new Despacho();
        despacho.setPedido(pedido);
        despacho.setMovil(movil);
        despacho.setObservacion(req.observacion());
        despacho.setEstado("PENDIENTE");

        pedido.setEstado("DESPACHO_ASIGNADO");
        movil.setEstado("ASIGNADO");

        pedidos.save(pedido);
        moviles.save(movil);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiDtos.despacho(repo.save(despacho)));
    }

    public record CambioEstado(String estado, String observacion) {}

    @PutMapping("/{id}/estado")
    @Transactional
    public ResponseEntity<?> estado(@PathVariable Long id, @RequestBody CambioEstado req) {
        Despacho despacho = repo.findById(id).orElse(null);
        if (despacho == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Despacho no encontrado"));
        }

        String nuevoEstado = req == null || req.estado() == null ? "" : req.estado().trim().toUpperCase(Locale.ROOT);
        if (!List.of("PENDIENTE", "EN_RUTA", "ENTREGADO", "CANCELADO").contains(nuevoEstado)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Estado no válido"));
        }

        String estadoActual = despacho.getEstado();
        if ("ENTREGADO".equals(estadoActual) || "CANCELADO".equals(estadoActual)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "El despacho ya está " + estadoActual.toLowerCase(Locale.ROOT) + " y no se puede modificar"));
        }

        if (nuevoEstado.equals(estadoActual)) {
            if (req.observacion() != null) {
                despacho.setObservacion(req.observacion());
            }
            return ResponseEntity.ok(ApiDtos.despacho(repo.save(despacho)));
        }

        if ("PENDIENTE".equals(estadoActual) && "ENTREGADO".equals(nuevoEstado)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Primero debe pasar el despacho a EN_RUTA antes de marcarlo como ENTREGADO"));
        }

        if ("EN_RUTA".equals(estadoActual) && "PENDIENTE".equals(nuevoEstado)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Un despacho en ruta no puede volver a estado PENDIENTE"));
        }

        despacho.setEstado(nuevoEstado);
        if (req.observacion() != null) {
            despacho.setObservacion(req.observacion());
        }

        if ("EN_RUTA".equals(nuevoEstado)) {
            if (despacho.getHoraSalida() == null) {
                despacho.setHoraSalida(LocalDateTime.now());
            }
            despacho.getPedido().setEstado("EN_RUTA");
        } else if ("ENTREGADO".equals(nuevoEstado)) {
            despacho.setHoraEntrega(LocalDateTime.now());
            despacho.getPedido().setEstado("ENTREGADO");
            despacho.getMovil().setEstado("DISPONIBLE");
        } else if ("CANCELADO".equals(nuevoEstado)) {
            despacho.getPedido().setEstado("PENDIENTE_DESPACHO");
            despacho.getMovil().setEstado("DISPONIBLE");
        }

        pedidos.save(despacho.getPedido());
        moviles.save(despacho.getMovil());
        return ResponseEntity.ok(ApiDtos.despacho(repo.save(despacho)));
    }
}
