package com.it.app.models.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.it.app.models.dao.IClienteDao;
import com.it.app.models.entity.Cliente;

@ExtendWith(MockitoExtension.class)
class ClienteServicemplTest {

    @Mock
    private IClienteDao clienteDao;

    @InjectMocks
    private ClienteServicempl clienteService;

    @Nested
    @DisplayName("findAll tests")
    class FindAllTests {

        @Test
        @DisplayName("findAll_givenExistingClientes_returnsAllClientes")
        void findAll_givenExistingClientes_returnsAllClientes() {
            Cliente cliente1 = new Cliente();
            cliente1.setId(1L);
            cliente1.setCorreo("test1@example.com");
            cliente1.setMusica("rock");

            Cliente cliente2 = new Cliente();
            cliente2.setId(2L);
            cliente2.setCorreo("test2@example.com");
            cliente2.setMusica("pop");

            when(clienteDao.findAll()).thenReturn(Arrays.asList(cliente1, cliente2));

            List<Cliente> result = clienteService.findAll();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(Cliente::getCorreo)
                    .containsExactly("test1@example.com", "test2@example.com");
            verify(clienteDao).findAll();
        }

        @Test
        @DisplayName("findAll_givenNoClientes_returnsEmptyList")
        void findAll_givenNoClientes_returnsEmptyList() {
            when(clienteDao.findAll()).thenReturn(Collections.emptyList());

            List<Cliente> result = clienteService.findAll();

            assertThat(result).isEmpty();
            verify(clienteDao).findAll();
        }
    }

    @Nested
    @DisplayName("findById tests")
    class FindByIdTests {

        @Test
        @DisplayName("findById_givenExistingId_returnsCliente")
        void findById_givenExistingId_returnsCliente() {
            Cliente cliente = new Cliente();
            cliente.setId(1L);
            cliente.setCorreo("test@example.com");
            cliente.setMusica("salsa");

            when(clienteDao.findById(1L)).thenReturn(Optional.of(cliente));

            Cliente result = clienteService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getCorreo()).isEqualTo("test@example.com");
            assertThat(result.getMusica()).isEqualTo("salsa");
            verify(clienteDao).findById(1L);
        }

        @Test
        @DisplayName("findById_givenNonExistingId_returnsNull")
        void findById_givenNonExistingId_returnsNull() {
            when(clienteDao.findById(999L)).thenReturn(Optional.empty());

            Cliente result = clienteService.findById(999L);

            assertThat(result).isNull();
            verify(clienteDao).findById(999L);
        }
    }

    @Nested
    @DisplayName("save tests")
    class SaveTests {

        @Test
        @DisplayName("save_givenNewCliente_savesAndReturnsCliente")
        void save_givenNewCliente_savesAndReturnsCliente() {
            Cliente cliente = new Cliente();
            cliente.setCorreo("new@example.com");
            cliente.setMusica("cumbia");

            Cliente savedCliente = new Cliente();
            savedCliente.setId(1L);
            savedCliente.setCorreo("new@example.com");
            savedCliente.setMusica("cumbia");

            when(clienteDao.save(any(Cliente.class))).thenReturn(savedCliente);

            Cliente result = clienteService.save(cliente);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getCorreo()).isEqualTo("new@example.com");
            verify(clienteDao).save(cliente);
        }

        @Test
        @DisplayName("save_givenClienteWithNullFields_savesCliente")
        void save_givenClienteWithNullFields_savesCliente() {
            Cliente cliente = new Cliente();
            cliente.setCorreo(null);
            cliente.setMusica(null);

            Cliente savedCliente = new Cliente();
            savedCliente.setId(1L);
            savedCliente.setCorreo(null);
            savedCliente.setMusica(null);

            when(clienteDao.save(any(Cliente.class))).thenReturn(savedCliente);

            Cliente result = clienteService.save(cliente);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            verify(clienteDao).save(cliente);
        }
    }

    @Nested
    @DisplayName("delete tests")
    class DeleteTests {

        @Test
        @DisplayName("delete_givenExistingId_deletesCliente")
        void delete_givenExistingId_deletesCliente() {
            doNothing().when(clienteDao).deleteById(anyLong());

            clienteService.delete(1L);

            verify(clienteDao).deleteById(1L);
        }
    }
}
