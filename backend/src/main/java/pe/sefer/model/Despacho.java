package pe.sefer.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="Despacho")
public class Despacho {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="pedidoId") private Pedido pedido;
 @ManyToOne(optional=false) @JoinColumn(name="movilId") private Movil movil;
 @Column(nullable=false) private LocalDateTime fechaAsignacion=LocalDateTime.now();
 private LocalDateTime horaSalida; private LocalDateTime horaEntrega;
 @Column(nullable=false,length=30) private String estado="PENDIENTE";
 @Column(length=300) private String observacion;
 public Long getId(){return id;} public void setId(Long v){id=v;} public Pedido getPedido(){return pedido;} public void setPedido(Pedido v){pedido=v;}
 public Movil getMovil(){return movil;} public void setMovil(Movil v){movil=v;} public LocalDateTime getFechaAsignacion(){return fechaAsignacion;} public void setFechaAsignacion(LocalDateTime v){fechaAsignacion=v;}
 public LocalDateTime getHoraSalida(){return horaSalida;} public void setHoraSalida(LocalDateTime v){horaSalida=v;} public LocalDateTime getHoraEntrega(){return horaEntrega;} public void setHoraEntrega(LocalDateTime v){horaEntrega=v;}
 public String getEstado(){return estado;} public void setEstado(String v){estado=v;} public String getObservacion(){return observacion;} public void setObservacion(String v){observacion=v;}
}
