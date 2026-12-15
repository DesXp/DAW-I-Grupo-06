package pe.sefer.api;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.sefer.repository.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ProductoRepository productos;
    private final ClienteRepository clientes;
    private final PedidoRepository pedidos;
    private final DespachoRepository despachos;
    private final MovilRepository moviles;

    @GetMapping
    public Map<String, Object> resumen() {
        return Map.of(
                "productos", productos.count(),
                "clientes", clientes.count(),
                "pedidos", pedidos.count(),
                "despachos", despachos.count(),
                "moviles", moviles.count(),
                "alertasStock", productos.listarAlertasStock().size()
        );
    }
}
