package com.it.app.models.dao;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;

import com.it.app.models.entity.Cliente;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
class ClienteDaoTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private IClienteDao clienteDao;

    @BeforeEach
    void setUp() {
        clienteDao.deleteAll();
        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("findAll tests")
    class FindAllTests {

        @Test
        @DisplayName("findAll_givenExistingClientes_returnsAllClientes")
        void findAll_givenExistingClientes_returnsAllClientes() {
            Cliente cliente1 = new Cliente();
            cliente1.setCorreo("test1@example.com");
            cliente1.setMusica("rock");
            entityManager.persist(cliente1);

            Cliente cliente2 = new Cliente();
            cliente2.setCorreo("test2@example.com");
            cliente2.setMusica("pop");
            entityManager.persist(cliente2);

            entityManager.flush();

            List<Cliente> result = (List<Cliente>) clienteDao.findAll();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(Cliente::getCorreo)
                    .containsExactlyInAnyOrder("test1@example.com", "test2@example.com");
        }

        @Test
        @DisplayName("findAll_givenNoClientes_returnsEmptyList")
        void findAll_givenNoClientes_returnsEmptyList() {
            List<Cliente> result = (List<Cliente>) clienteDao.findAll();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findById tests")
    class FindByIdTests {

        @Test
        @DisplayName("findById_givenExistingId_returnsCliente")
        void findById_givenExistingId_returnsCliente() {
            Cliente cliente = new Cliente();
            cliente.setCorreo("test@example.com");
            cliente.setMusica("salsa");
            Cliente savedCliente = entityManager.persistAndFlush(cliente);

            Optional<Cliente> result = clienteDao.findById(savedCliente.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getCorreo()).isEqualTo("test@example.com");
            assertThat(result.get().getMusica()).isEqualTo("salsa");
        }

        @Test
        @DisplayName("findById_givenNonExistingId_returnsEmpty")
        void findById_givenNonExistingId_returnsEmpty() {
            Optional<Cliente> result = clienteDao.findById(999L);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("save tests")
    class SaveTests {

        @Test
        @DisplayName("save_givenNewCliente_persistsCliente")
        void save_givenNewCliente_persistsCliente() {
            Cliente cliente = new Cliente();
            cliente.setCorreo("new@example.com");
            cliente.setMusica("cumbia");

            Cliente savedCliente = clienteDao.save(cliente);

            assertThat(savedCliente.getId()).isNotNull();
            assertThat(savedCliente.getCorreo()).isEqualTo("new@example.com");
            assertThat(savedCliente.getMusica()).isEqualTo("cumbia");

            Cliente foundCliente = entityManager.find(Cliente.class, savedCliente.getId());
            assertThat(foundCliente).isNotNull();
            assertThat(foundCliente.getCorreo()).isEqualTo("new@example.com");
        }

        @Test
        @DisplayName("save_givenExistingCliente_updatesCliente")
        void save_givenExistingCliente_updatesCliente() {
            Cliente cliente = new Cliente();
            cliente.setCorreo("original@example.com");
            cliente.setMusica("rock");
            Cliente savedCliente = entityManager.persistAndFlush(cliente);

            savedCliente.setCorreo("updated@example.com");
            savedCliente.setMusica("metal");
            clienteDao.save(savedCliente);
            entityManager.flush();

            Cliente foundCliente = entityManager.find(Cliente.class, savedCliente.getId());
            assertThat(foundCliente.getCorreo()).isEqualTo("updated@example.com");
            assertThat(foundCliente.getMusica()).isEqualTo("metal");
        }

        @Test
        @DisplayName("save_givenClienteWithNullFields_persistsCliente")
        void save_givenClienteWithNullFields_persistsCliente() {
            Cliente cliente = new Cliente();
            cliente.setCorreo(null);
            cliente.setMusica(null);

            Cliente savedCliente = clienteDao.save(cliente);

            assertThat(savedCliente.getId()).isNotNull();
            assertThat(savedCliente.getCorreo()).isNull();
            assertThat(savedCliente.getMusica()).isNull();
        }
    }

    @Nested
    @DisplayName("deleteById tests")
    class DeleteByIdTests {

        @Test
        @DisplayName("deleteById_givenExistingId_deletesCliente")
        void deleteById_givenExistingId_deletesCliente() {
            Cliente cliente = new Cliente();
            cliente.setCorreo("todelete@example.com");
            cliente.setMusica("reggaeton");
            Cliente savedCliente = entityManager.persistAndFlush(cliente);
            Long id = savedCliente.getId();

            clienteDao.deleteById(id);
            entityManager.flush();

            Cliente foundCliente = entityManager.find(Cliente.class, id);
            assertThat(foundCliente).isNull();
        }
    }

    @Nested
    @DisplayName("count tests")
    class CountTests {

        @Test
        @DisplayName("count_givenNoClientes_returnsZero")
        void count_givenNoClientes_returnsZero() {
            long count = clienteDao.count();

            assertThat(count).isZero();
        }

        @Test
        @DisplayName("count_givenMultipleClientes_returnsCorrectCount")
        void count_givenMultipleClientes_returnsCorrectCount() {
            Cliente cliente1 = new Cliente();
            cliente1.setCorreo("test1@example.com");
            entityManager.persist(cliente1);

            Cliente cliente2 = new Cliente();
            cliente2.setCorreo("test2@example.com");
            entityManager.persist(cliente2);

            Cliente cliente3 = new Cliente();
            cliente3.setCorreo("test3@example.com");
            entityManager.persist(cliente3);

            entityManager.flush();

            long count = clienteDao.count();

            assertThat(count).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("existsById tests")
    class ExistsByIdTests {

        @Test
        @DisplayName("existsById_givenExistingId_returnsTrue")
        void existsById_givenExistingId_returnsTrue() {
            Cliente cliente = new Cliente();
            cliente.setCorreo("exists@example.com");
            Cliente savedCliente = entityManager.persistAndFlush(cliente);

            boolean exists = clienteDao.existsById(savedCliente.getId());

            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("existsById_givenNonExistingId_returnsFalse")
        void existsById_givenNonExistingId_returnsFalse() {
            boolean exists = clienteDao.existsById(999L);

            assertThat(exists).isFalse();
        }
    }
}
