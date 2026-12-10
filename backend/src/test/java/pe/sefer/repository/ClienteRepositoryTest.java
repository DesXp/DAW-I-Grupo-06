package pe.sefer.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pe.sefer.model.Cliente;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    private Cliente crearClienteDePrueba(String razonSocial, String documento) {
        Cliente cliente = new Cliente();
        cliente.setRazonSocial(razonSocial);
        cliente.setDocumento(documento);
        cliente.setTelefono("999888777");
        cliente.setDireccion("Av. Venezuela 1450");
        cliente.setDistrito("Breña");
        cliente.setReferencia("Cerca al ovalo");
        cliente.setActivo(true);
        return cliente;
    }

    @Test
    void debeInsertarCliente() {
        Cliente guardado = clienteRepository.save(crearClienteDePrueba("Bodega Prueba SAC", "20123456789"));

        assertThat(guardado.getId()).isNotNull();
        assertThat(guardado.getRazonSocial()).isEqualTo("Bodega Prueba SAC");
    }

    @Test
    void debeListarClientes() {
        clienteRepository.save(crearClienteDePrueba("Minimarket Listado", "10456789012"));

        List<Cliente> clientes = clienteRepository.findAll();

        assertThat(clientes).isNotEmpty();
        assertThat(clientes).anyMatch(c -> "Minimarket Listado".equals(c.getRazonSocial()));
    }

    @Test
    void debeActualizarCliente() {
        Cliente guardado = clienteRepository.save(crearClienteDePrueba("Cliente Original", "10111222333"));

        guardado.setRazonSocial("Cliente Modificado");
        guardado.setDistrito("Pueblo Libre");
        clienteRepository.saveAndFlush(guardado);

        Cliente actualizado = clienteRepository.findById(guardado.getId()).orElseThrow();
        assertThat(actualizado.getRazonSocial()).isEqualTo("Cliente Modificado");
        assertThat(actualizado.getDistrito()).isEqualTo("Pueblo Libre");
    }

    @Test
    void debeEliminarCliente() {
        Cliente guardado = clienteRepository.save(crearClienteDePrueba("Cliente Temporal", "10999888777"));
        Long id = guardado.getId();

        clienteRepository.deleteById(id);
        clienteRepository.flush();

        Optional<Cliente> resultado = clienteRepository.findById(id);
        assertThat(resultado).isEmpty();
    }
}
