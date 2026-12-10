package pe.sefer.model;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="DetallePedido")
public class DetallePedido {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="pedidoId") private Pedido pedido;
 @ManyToOne(optional=false) @JoinColumn(name="productoId") private Producto producto;
 @Column(nullable=false) private Integer cantidad;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal precioUnitario;
 public Long getId(){return id;} public void setId(Long v){id=v;} public Pedido getPedido(){return pedido;} public void setPedido(Pedido v){pedido=v;}
 public Producto getProducto(){return producto;} public void setProducto(Producto v){producto=v;} public Integer getCantidad(){return cantidad;} public void setCantidad(Integer v){cantidad=v;}
 public BigDecimal getPrecioUnitario(){return precioUnitario;} public void setPrecioUnitario(BigDecimal v){precioUnitario=v;}
}
