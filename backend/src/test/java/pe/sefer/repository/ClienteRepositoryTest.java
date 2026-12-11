package pe.sefer.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pe.sefer.model.Cliente;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository repo;

    @Test
    void pruebaInsertar() {
        Cliente cliente = new Cliente();
        cliente.setRazonSocial("Bodega Prueba SAC");
        cliente.setDocumento("20123456789");
        cliente.setTelefono("999888777");
        cliente.setDireccion("Av. Venezuela 1450");
        cliente.setDistrito("Breña");
        cliente.setReferencia("Cerca al óvalo");
        cliente.setActivo(true);

        Cliente guardado = repo.save(cliente);

        assertNotNull(guardado.getId());
        assertEquals("Bodega Prueba SAC", guardado.getRazonSocial());
    }

    @Test
    void pruebaListar() {
        Cliente cliente = new Cliente();
        cliente.setRazonSocial("Minimarket Listado");
        cliente.setDocumento("10456789012");
        cliente.setTelefono("999111222");
        cliente.setDireccion("Jr. Huancayo 320");
        cliente.setDistrito("Breña");
        cliente.setActivo(true);
        repo.save(cliente);

        List<Cliente> lista = repo.findAll();

        assertFalse(lista.isEmpty());
        assertTrue(lista.stream().anyMatch(c -> "Minimarket Listado".equals(c.getRazonSocial())));
    }

    @Test
    void pruebaActualizar() {
        Cliente cliente = new Cliente();
        cliente.setRazonSocial("Cliente Original");
        cliente.setDocumento("10111222333");
        cliente.setTelefono("988777666");
        cliente.setDireccion("Av. Arica 410");
        cliente.setDistrito("Breña");
        cliente.setActivo(true);
        Cliente guardado = repo.save(cliente);

        guardado.setRazonSocial("Cliente Modificado");
        guardado.setDistrito("Pueblo Libre");
        repo.saveAndFlush(guardado);

        Cliente actualizado = repo.findById(guardado.getId()).orElseThrow();
        assertEquals("Cliente Modificado", actualizado.getRazonSocial());
        assertEquals("Pueblo Libre", actualizado.getDistrito());
    }

    @Test
    void pruebaEliminar() {
        Cliente cliente = new Cliente();
        cliente.setRazonSocial("Cliente Temporal");
        cliente.setDocumento("10999888777");
        cliente.setTelefono("977666555");
        cliente.setDireccion("Av. Brasil 900");
        cliente.setDistrito("Breña");
        cliente.setActivo(true);
        Cliente guardado = repo.save(cliente);
        Long id = guardado.getId();

        repo.deleteById(id);
        repo.flush();

        assertTrue(repo.findById(id).isEmpty());
    }
}
