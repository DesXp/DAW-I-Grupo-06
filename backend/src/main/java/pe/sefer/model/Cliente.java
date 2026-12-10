package pe.sefer.model;
import jakarta.persistence.*;
@Entity @Table(name="Cliente")
public class Cliente {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=150) private String razonSocial;
 private String documento; private String telefono;
 @Column(nullable=false) private String direccion;
 @Column(nullable=false) private String distrito;
 private String referencia; private Boolean activo=true;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getRazonSocial(){return razonSocial;} public void setRazonSocial(String v){razonSocial=v;}
 public String getDocumento(){return documento;} public void setDocumento(String v){documento=v;}
 public String getTelefono(){return telefono;} public void setTelefono(String v){telefono=v;}
 public String getDireccion(){return direccion;} public void setDireccion(String v){direccion=v;}
 public String getDistrito(){return distrito;} public void setDistrito(String v){distrito=v;}
 public String getReferencia(){return referencia;} public void setReferencia(String v){referencia=v;}
 public Boolean getActivo(){return activo;} public void setActivo(Boolean v){activo=v;}
}
