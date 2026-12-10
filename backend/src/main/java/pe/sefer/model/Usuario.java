package pe.sefer.model;
import jakarta.persistence.*;
@Entity @Table(name="Usuario")
public class Usuario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=60) private String username;
 @Column(name="passwordHash",nullable=false,length=100) private String passwordHash;
 @Column(nullable=false,length=120) private String nombreCompleto;
 @Column(nullable=false,length=30) private String rol="ADMIN";
 private Boolean activo=true;
 public Long getId(){return id;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
 public String getNombreCompleto(){return nombreCompleto;} public void setNombreCompleto(String v){nombreCompleto=v;}
 public String getRol(){return rol;} public void setRol(String v){rol=v;}
 public Boolean getActivo(){return activo;} public void setActivo(Boolean v){activo=v;}
}
