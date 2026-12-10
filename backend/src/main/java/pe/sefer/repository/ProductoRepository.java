package pe.sefer.repository;
import pe.sefer.model.Producto; import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductoRepository extends JpaRepository<Producto,Long> { boolean existsByCodigo(String codigo); }
