package pe.sefer.model;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime; import java.util.ArrayList; import java.util.List;
@Entity @Table(name="Pedido")
public class Pedido {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="clienteId") private Cliente cliente;
 @Column(nullable=false) private LocalDateTime fecha=LocalDateTime.now();
 @Column(nullable=false,length=30) private String estado="REGISTRADO";
 @Column(nullable=false,precision=12,scale=2) private BigDecimal total=BigDecimal.ZERO;
 @Column(length=300) private String observacion;
 @OneToMany(mappedBy="pedido",cascade=CascadeType.ALL,orphanRemoval=true) private List<DetallePedido> detalles=new ArrayList<>();
 public Long getId(){return id;} public void setId(Long v){id=v;} public Cliente getCliente(){return cliente;} public void setCliente(Cliente v){cliente=v;}
 public LocalDateTime getFecha(){return fecha;} public void setFecha(LocalDateTime v){fecha=v;} public String getEstado(){return estado;} public void setEstado(String v){estado=v;}
 public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;} public String getObservacion(){return observacion;} public void setObservacion(String v){observacion=v;}
 public List<DetallePedido> getDetalles(){return detalles;} public void setDetalles(List<DetallePedido> v){detalles=v;}
}
