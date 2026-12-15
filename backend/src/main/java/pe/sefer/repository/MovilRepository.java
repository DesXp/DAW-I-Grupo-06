package pe.sefer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.sefer.model.Movil;

public interface MovilRepository extends JpaRepository<Movil, Long> {
    boolean existsByPlacaIgnoreCase(String placa);
    boolean existsByPlacaIgnoreCaseAndIdNot(String placa, Long id);
}
