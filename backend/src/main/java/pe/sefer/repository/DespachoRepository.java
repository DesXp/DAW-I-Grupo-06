package pe.sefer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.sefer.model.Despacho;

import java.util.List;

public interface DespachoRepository extends JpaRepository<Despacho, Long> {
    boolean existsByPedidoIdAndEstadoIn(Long pedidoId, List<String> estados);
    boolean existsByMovilIdAndEstadoIn(Long movilId, List<String> estados);
}
