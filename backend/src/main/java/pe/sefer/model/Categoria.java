package pe.sefer.model;
import jakarta.persistence.*;
@Entity @Table(name="Categoria")
public class Categoria {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=80) private String nombre;
 private String descripcion; private Boolean activo=true;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
 public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;}
 public Boolean getActivo(){return activo;} public void setActivo(Boolean v){activo=v;}
}
