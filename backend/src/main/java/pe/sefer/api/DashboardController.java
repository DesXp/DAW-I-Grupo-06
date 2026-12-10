package pe.sefer.api;
import pe.sefer.repository.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/dashboard") public class DashboardController {
 private final ProductoRepository productos;private final ClienteRepository clientes;private final PedidoRepository pedidos;private final DespachoRepository despachos;private final MovilRepository moviles;
 public DashboardController(ProductoRepository p,ClienteRepository c,PedidoRepository pe,DespachoRepository d,MovilRepository m){productos=p;clientes=c;pedidos=pe;despachos=d;moviles=m;}
 @GetMapping public Map<String,Object> resumen(){return Map.of("productos",productos.count(),"clientes",clientes.count(),"pedidos",pedidos.count(),"despachos",despachos.count(),"moviles",moviles.count(),"alertasStock",productos.findAll().stream().filter(p->p.getStock()!=null&&p.getStockMinimo()!=null&&p.getStock()<=p.getStockMinimo()).count());}
}
