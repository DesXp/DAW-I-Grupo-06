package pe.sefer.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="MovimientoStock")
public class MovimientoStock {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="productoId") private Producto producto;
 @Column(nullable=false,length=20) private String tipo;
 @Column(nullable=false) private Integer cantidad;
 @Column(nullable=false,length=200) private String motivo;
 @Column(nullable=false) private LocalDateTime fecha=LocalDateTime.now();
 public Long getId(){return id;} public void setId(Long v){id=v;} public Producto getProducto(){return producto;} public void setProducto(Producto v){producto=v;}
 public String getTipo(){return tipo;} public void setTipo(String v){tipo=v;} public Integer getCantidad(){return cantidad;} public void setCantidad(Integer v){cantidad=v;}
 public String getMotivo(){return motivo;} public void setMotivo(String v){motivo=v;} public LocalDateTime getFecha(){return fecha;} public void setFecha(LocalDateTime v){fecha=v;}
}
