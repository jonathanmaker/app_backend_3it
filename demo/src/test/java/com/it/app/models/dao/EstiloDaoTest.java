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

import com.it.app.models.entity.EstiloMusical;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
class EstiloDaoTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private IEstiloDao estiloDao;

    @BeforeEach
    void setUp() {
        estiloDao.deleteAll();
        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("findAll tests")
    class FindAllTests {

        @Test
        @DisplayName("findAll_givenExistingEstilos_returnsAllEstilos")
        void findAll_givenExistingEstilos_returnsAllEstilos() {
            EstiloMusical estilo1 = new EstiloMusical();
            estilo1.setEstilo("rock");
            entityManager.persist(estilo1);

            EstiloMusical estilo2 = new EstiloMusical();
            estilo2.setEstilo("pop");
            entityManager.persist(estilo2);

            entityManager.flush();

            List<EstiloMusical> result = (List<EstiloMusical>) estiloDao.findAll();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(EstiloMusical::getEstilo)
                    .containsExactlyInAnyOrder("rock", "pop");
        }

        @Test
        @DisplayName("findAll_givenNoEstilos_returnsEmptyList")
        void findAll_givenNoEstilos_returnsEmptyList() {
            List<EstiloMusical> result = (List<EstiloMusical>) estiloDao.findAll();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findById tests")
    class FindByIdTests {

        @Test
        @DisplayName("findById_givenExistingId_returnsEstilo")
        void findById_givenExistingId_returnsEstilo() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo("salsa");
            EstiloMusical savedEstilo = entityManager.persistAndFlush(estilo);

            Optional<EstiloMusical> result = estiloDao.findById(savedEstilo.getId());

            assertThat(result).isPresent();
            assertThat(result.get().getEstilo()).isEqualTo("salsa");
        }

        @Test
        @DisplayName("findById_givenNonExistingId_returnsEmpty")
        void findById_givenNonExistingId_returnsEmpty() {
            Optional<EstiloMusical> result = estiloDao.findById(999L);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("save tests")
    class SaveTests {

        @Test
        @DisplayName("save_givenNewEstilo_persistsEstilo")
        void save_givenNewEstilo_persistsEstilo() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo("cumbia");

            EstiloMusical savedEstilo = estiloDao.save(estilo);

            assertThat(savedEstilo.getId()).isNotNull();
            assertThat(savedEstilo.getEstilo()).isEqualTo("cumbia");

            EstiloMusical foundEstilo = entityManager.find(EstiloMusical.class, savedEstilo.getId());
            assertThat(foundEstilo).isNotNull();
            assertThat(foundEstilo.getEstilo()).isEqualTo("cumbia");
        }

        @Test
        @DisplayName("save_givenExistingEstilo_updatesEstilo")
        void save_givenExistingEstilo_updatesEstilo() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo("rock");
            EstiloMusical savedEstilo = entityManager.persistAndFlush(estilo);

            savedEstilo.setEstilo("metal");
            estiloDao.save(savedEstilo);
            entityManager.flush();

            EstiloMusical foundEstilo = entityManager.find(EstiloMusical.class, savedEstilo.getId());
            assertThat(foundEstilo.getEstilo()).isEqualTo("metal");
        }

        @Test
        @DisplayName("save_givenEstiloWithNullFields_persistsEstilo")
        void save_givenEstiloWithNullFields_persistsEstilo() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo(null);

            EstiloMusical savedEstilo = estiloDao.save(estilo);

            assertThat(savedEstilo.getId()).isNotNull();
            assertThat(savedEstilo.getEstilo()).isNull();
        }
    }

    @Nested
    @DisplayName("deleteById tests")
    class DeleteByIdTests {

        @Test
        @DisplayName("deleteById_givenExistingId_deletesEstilo")
        void deleteById_givenExistingId_deletesEstilo() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo("reggaeton");
            EstiloMusical savedEstilo = entityManager.persistAndFlush(estilo);
            Long id = savedEstilo.getId();

            estiloDao.deleteById(id);
            entityManager.flush();

            EstiloMusical foundEstilo = entityManager.find(EstiloMusical.class, id);
            assertThat(foundEstilo).isNull();
        }
    }

    @Nested
    @DisplayName("count tests")
    class CountTests {

        @Test
        @DisplayName("count_givenNoEstilos_returnsZero")
        void count_givenNoEstilos_returnsZero() {
            long count = estiloDao.count();

            assertThat(count).isZero();
        }

        @Test
        @DisplayName("count_givenMultipleEstilos_returnsCorrectCount")
        void count_givenMultipleEstilos_returnsCorrectCount() {
            EstiloMusical estilo1 = new EstiloMusical();
            estilo1.setEstilo("rock");
            entityManager.persist(estilo1);

            EstiloMusical estilo2 = new EstiloMusical();
            estilo2.setEstilo("pop");
            entityManager.persist(estilo2);

            EstiloMusical estilo3 = new EstiloMusical();
            estilo3.setEstilo("jazz");
            entityManager.persist(estilo3);

            entityManager.flush();

            long count = estiloDao.count();

            assertThat(count).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("existsById tests")
    class ExistsByIdTests {

        @Test
        @DisplayName("existsById_givenExistingId_returnsTrue")
        void existsById_givenExistingId_returnsTrue() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo("blues");
            EstiloMusical savedEstilo = entityManager.persistAndFlush(estilo);

            boolean exists = estiloDao.existsById(savedEstilo.getId());

            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("existsById_givenNonExistingId_returnsFalse")
        void existsById_givenNonExistingId_returnsFalse() {
            boolean exists = estiloDao.existsById(999L);

            assertThat(exists).isFalse();
        }
    }
}
