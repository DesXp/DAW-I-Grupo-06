package pe.sefer.service;
import pe.sefer.model.*; import pe.sefer.repository.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal; import java.util.*;
@Service public class PedidoService {
 private final PedidoRepository pedidos; private final ClienteRepository clientes; private final ProductoRepository productos; private final MovimientoStockRepository movimientos;
 public PedidoService(PedidoRepository p,ClienteRepository c,ProductoRepository pr,MovimientoStockRepository m){pedidos=p;clientes=c;productos=pr;movimientos=m;}
 public record Item(Long productoId,Integer cantidad){}
 public record CrearPedido(Long clienteId,String observacion,List<Item> items){}
 @Transactional public Pedido crear(CrearPedido req){
  if(req.items()==null||req.items().isEmpty()) throw new IllegalArgumentException("Agrega al menos un producto al pedido");
  Cliente c=clientes.findById(req.clienteId()).orElseThrow(()->new IllegalArgumentException("Cliente no encontrado"));
  Pedido p=new Pedido();p.setCliente(c);p.setObservacion(req.observacion());p.setEstado("PENDIENTE_DESPACHO");p.setFecha(java.time.LocalDateTime.now());p.setTotal(BigDecimal.ZERO);
  BigDecimal total=BigDecimal.ZERO;
  for(Item item:req.items()){
   if(item.cantidad()==null||item.cantidad()<=0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
   Producto prod=productos.findById(item.productoId()).orElseThrow(()->new IllegalArgumentException("Producto no encontrado"));
   if(!Boolean.TRUE.equals(prod.getActivo())) throw new IllegalArgumentException("El producto "+prod.getNombre()+" está inactivo");
   if(prod.getStock()==null||prod.getStock()<item.cantidad()) throw new IllegalArgumentException("Stock insuficiente para "+prod.getNombre());
   prod.setStock(prod.getStock()-item.cantidad());productos.save(prod);
   DetallePedido d=new DetallePedido();d.setPedido(p);d.setProducto(prod);d.setCantidad(item.cantidad());d.setPrecioUnitario(prod.getPrecioVenta());p.getDetalles().add(d);
   total=total.add(prod.getPrecioVenta().multiply(BigDecimal.valueOf(item.cantidad())));
   MovimientoStock ms=new MovimientoStock();ms.setProducto(prod);ms.setTipo("SALIDA");ms.setCantidad(item.cantidad());ms.setMotivo("Salida por pedido nuevo");movimientos.save(ms);
  }
  p.setTotal(total);return pedidos.save(p);
 }
}
