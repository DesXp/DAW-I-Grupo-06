package pe.sefer.model;
import jakarta.persistence.*;
@Entity @Table(name="Movil")
public class Movil {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=15) private String placa;
 @Column(nullable=false,length=100) private String descripcion;
 @Column(length=120) private String conductor;
 @Column(nullable=false,length=30) private String estado="DISPONIBLE";
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getPlaca(){return placa;} public void setPlaca(String v){placa=v;}
 public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;}
 public String getConductor(){return conductor;} public void setConductor(String v){conductor=v;}
 public String getEstado(){return estado;} public void setEstado(String v){estado=v;}
}
