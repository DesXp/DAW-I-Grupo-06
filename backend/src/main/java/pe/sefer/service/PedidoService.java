package pe.sefer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.sefer.model.*;
import pe.sefer.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final MovimientoStockRepository movimientos;

    public record Item(Long productoId, Integer cantidad) {}
    public record CrearPedido(Long clienteId, String observacion, List<Item> items) {}

    @Transactional
    public Pedido crear(CrearPedido req) {
        if (req == null || req.items() == null || req.items().isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto al pedido");
        }
        if (req.clienteId() == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente");
        }

        Cliente cliente = clientes.findById(req.clienteId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        if (!Boolean.TRUE.equals(cliente.getActivo())) {
            throw new IllegalArgumentException("El cliente seleccionado está inactivo");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setObservacion(req.observacion());
        pedido.setEstado("PENDIENTE_DESPACHO");
        pedido.setFecha(LocalDateTime.now());
        pedido.setTotal(BigDecimal.ZERO);

        BigDecimal total = BigDecimal.ZERO;

        for (Item item : req.items()) {
            if (item.productoId() == null) {
                throw new IllegalArgumentException("Debe seleccionar un producto válido");
            }
            if (item.cantidad() == null || item.cantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
            }

            Producto producto = productos.findById(item.productoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " está inactivo");
            }
            if (producto.getStock() == null || producto.getStock() < item.cantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre());
            }

            producto.setStock(producto.getStock() - item.cantidad());
            productos.save(producto);

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecioVenta());
            pedido.getDetalles().add(detalle);

            total = total.add(producto.getPrecioVenta().multiply(BigDecimal.valueOf(item.cantidad())));
        }

        pedido.setTotal(total);
        Pedido pedidoGuardado = pedidos.save(pedido);

        for (DetallePedido detalle : pedidoGuardado.getDetalles()) {
            MovimientoStock mov = new MovimientoStock();
            mov.setProducto(detalle.getProducto());
            mov.setTipo("SALIDA");
            mov.setCantidad(detalle.getCantidad());
            mov.setMotivo("Salida por pedido #" + pedidoGuardado.getId());
            movimientos.save(mov);
        }

        return pedidoGuardado;
    }
}
