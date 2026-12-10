package pe.sefer.api;
import pe.sefer.model.*; import pe.sefer.repository.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime; import java.util.*;
@RestController @RequestMapping("/api/despachos") public class DespachoController {
 private final DespachoRepository repo; private final PedidoRepository pedidos; private final MovilRepository moviles;
 public DespachoController(DespachoRepository r,PedidoRepository p,MovilRepository m){repo=r;pedidos=p;moviles=m;}
 @GetMapping public List<ApiDtos.DespachoDto> all(){return repo.findAll().stream().map(ApiDtos::despacho).toList();}
 public record Crear(Long pedidoId,Long movilId,String observacion){}
 @PostMapping @Transactional public ResponseEntity<?> create(@RequestBody Crear x){
  Pedido p=pedidos.findById(x.pedidoId()).orElse(null);Movil m=moviles.findById(x.movilId()).orElse(null);
  if(p==null||m==null)return ResponseEntity.badRequest().body(Map.of("message","Selecciona un pedido y un móvil válidos"));
  if(!List.of("REGISTRADO","PENDIENTE_DESPACHO").contains(p.getEstado()))return ResponseEntity.badRequest().body(Map.of("message","El pedido ya tiene un despacho o no está disponible"));
  if(!"DISPONIBLE".equals(m.getEstado()))return ResponseEntity.badRequest().body(Map.of("message","El móvil no está disponible"));
  Despacho d=new Despacho();d.setPedido(p);d.setMovil(m);d.setObservacion(x.observacion());d.setEstado("PENDIENTE");p.setEstado("DESPACHO_ASIGNADO");m.setEstado("ASIGNADO");pedidos.save(p);moviles.save(m);return ResponseEntity.status(201).body(ApiDtos.despacho(repo.save(d)));
 }
 public record CambioEstado(String estado,String observacion){}
 @PutMapping("/{id}/estado") @Transactional public ResponseEntity<?> estado(@PathVariable Long id,@RequestBody CambioEstado x){
  Despacho d=repo.findById(id).orElse(null);if(d==null)return ResponseEntity.notFound().build();String e=x.estado()==null?"":x.estado().toUpperCase(Locale.ROOT);
  if(!List.of("PENDIENTE","EN_RUTA","ENTREGADO","CANCELADO").contains(e))return ResponseEntity.badRequest().body(Map.of("message","Estado no válido"));
  d.setEstado(e);if(x.observacion()!=null)d.setObservacion(x.observacion());
  if("EN_RUTA".equals(e)){d.setHoraSalida(LocalDateTime.now());d.getPedido().setEstado("EN_RUTA");}
  if("ENTREGADO".equals(e)){d.setHoraEntrega(LocalDateTime.now());d.getPedido().setEstado("ENTREGADO");d.getMovil().setEstado("DISPONIBLE");}
  if("CANCELADO".equals(e)){d.getPedido().setEstado("PENDIENTE_DESPACHO");d.getMovil().setEstado("DISPONIBLE");}
  pedidos.save(d.getPedido());moviles.save(d.getMovil());return ResponseEntity.ok(ApiDtos.despacho(repo.save(d)));
 }
}
