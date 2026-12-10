package pe.sefer.model;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="Producto")
public class Producto {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=30) private String codigo;
 @Column(nullable=false,length=120) private String nombre;
 @Column(nullable=false,length=80) private String marca;
 @Column(nullable=false,length=80) private String presentacion;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal precioCompra;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal precioVenta;
 private Integer stock; private Integer stockMinimo; private Boolean activo=true;
 @ManyToOne @JoinColumn(name="categoriaId",nullable=false) private Categoria categoria;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCodigo(){return codigo;} public void setCodigo(String v){codigo=v;}
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
 public String getMarca(){return marca;} public void setMarca(String v){marca=v;}
 public String getPresentacion(){return presentacion;} public void setPresentacion(String v){presentacion=v;}
 public BigDecimal getPrecioCompra(){return precioCompra;} public void setPrecioCompra(BigDecimal v){precioCompra=v;}
 public BigDecimal getPrecioVenta(){return precioVenta;} public void setPrecioVenta(BigDecimal v){precioVenta=v;}
 public Integer getStock(){return stock;} public void setStock(Integer v){stock=v;}
 public Integer getStockMinimo(){return stockMinimo;} public void setStockMinimo(Integer v){stockMinimo=v;}
 public Boolean getActivo(){return activo;} public void setActivo(Boolean v){activo=v;}
 public Categoria getCategoria(){return categoria;} public void setCategoria(Categoria v){categoria=v;}
}
