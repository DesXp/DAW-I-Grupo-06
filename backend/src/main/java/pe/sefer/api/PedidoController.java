package pe.sefer.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.sefer.repository.PedidoRepository;
import pe.sefer.service.PedidoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoRepository repo;
    private final PedidoService service;

    @GetMapping
    public List<ApiDtos.PedidoDto> all() {
        return repo.findAll().stream().map(ApiDtos::pedido).toList();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody PedidoService.CrearPedido req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiDtos.pedido(service.crear(req)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> one(@PathVariable Long id) {
        return repo.findById(id)
                .<ResponseEntity<?>>map(p -> ResponseEntity.ok(ApiDtos.pedido(p)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Pedido no encontrado")));
    }
}
