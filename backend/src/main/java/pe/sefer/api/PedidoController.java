package pe.sefer.api;
import pe.sefer.model.Pedido; import pe.sefer.repository.PedidoRepository; import pe.sefer.service.PedidoService;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/pedidos") public class PedidoController {
 private final PedidoRepository repo; private final PedidoService service;
 public PedidoController(PedidoRepository r,PedidoService s){repo=r;service=s;}
 @GetMapping public List<ApiDtos.PedidoDto> all(){return repo.findAll().stream().map(ApiDtos::pedido).toList();}
 @PostMapping public ResponseEntity<?> create(@RequestBody PedidoService.CrearPedido req){try{return ResponseEntity.status(201).body(ApiDtos.pedido(service.crear(req)));}catch(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("message",e.getMessage()));}}
 @GetMapping("/{id}") public ResponseEntity<?> one(@PathVariable Long id){return repo.findById(id).<ResponseEntity<?>>map(p->ResponseEntity.ok(ApiDtos.pedido(p))).orElseGet(()->ResponseEntity.notFound().build());}
}
