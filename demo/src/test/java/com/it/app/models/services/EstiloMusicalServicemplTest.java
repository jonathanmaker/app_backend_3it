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

import com.it.app.models.dao.IEstiloDao;
import com.it.app.models.entity.EstiloMusical;

@ExtendWith(MockitoExtension.class)
class EstiloMusicalServicemplTest {

    @Mock
    private IEstiloDao estiloDao;

    @InjectMocks
    private EstiloMusicalServicempl estiloMusicalService;

    @Nested
    @DisplayName("findAll tests")
    class FindAllTests {

        @Test
        @DisplayName("findAll_givenExistingEstilos_returnsAllEstilos")
        void findAll_givenExistingEstilos_returnsAllEstilos() {
            EstiloMusical estilo1 = new EstiloMusical();
            estilo1.setId(1L);
            estilo1.setEstilo("rock");

            EstiloMusical estilo2 = new EstiloMusical();
            estilo2.setId(2L);
            estilo2.setEstilo("pop");

            when(estiloDao.findAll()).thenReturn(Arrays.asList(estilo1, estilo2));

            List<EstiloMusical> result = estiloMusicalService.findAll();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(EstiloMusical::getEstilo)
                    .containsExactly("rock", "pop");
            verify(estiloDao).findAll();
        }

        @Test
        @DisplayName("findAll_givenNoEstilos_returnsEmptyList")
        void findAll_givenNoEstilos_returnsEmptyList() {
            when(estiloDao.findAll()).thenReturn(Collections.emptyList());

            List<EstiloMusical> result = estiloMusicalService.findAll();

            assertThat(result).isEmpty();
            verify(estiloDao).findAll();
        }
    }

    @Nested
    @DisplayName("findById tests")
    class FindByIdTests {

        @Test
        @DisplayName("findById_givenExistingId_returnsEstilo")
        void findById_givenExistingId_returnsEstilo() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setId(1L);
            estilo.setEstilo("salsa");

            when(estiloDao.findById(1L)).thenReturn(Optional.of(estilo));

            EstiloMusical result = estiloMusicalService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getEstilo()).isEqualTo("salsa");
            verify(estiloDao).findById(1L);
        }

        @Test
        @DisplayName("findById_givenNonExistingId_returnsNull")
        void findById_givenNonExistingId_returnsNull() {
            when(estiloDao.findById(999L)).thenReturn(Optional.empty());

            EstiloMusical result = estiloMusicalService.findById(999L);

            assertThat(result).isNull();
            verify(estiloDao).findById(999L);
        }
    }

    @Nested
    @DisplayName("save tests")
    class SaveTests {

        @Test
        @DisplayName("save_givenNewEstilo_savesAndReturnsEstilo")
        void save_givenNewEstilo_savesAndReturnsEstilo() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo("cumbia");

            EstiloMusical savedEstilo = new EstiloMusical();
            savedEstilo.setId(1L);
            savedEstilo.setEstilo("cumbia");

            when(estiloDao.save(any(EstiloMusical.class))).thenReturn(savedEstilo);

            EstiloMusical result = estiloMusicalService.save(estilo);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getEstilo()).isEqualTo("cumbia");
            verify(estiloDao).save(estilo);
        }

        @Test
        @DisplayName("save_givenEstiloWithNullFields_savesEstilo")
        void save_givenEstiloWithNullFields_savesEstilo() {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo(null);

            EstiloMusical savedEstilo = new EstiloMusical();
            savedEstilo.setId(1L);
            savedEstilo.setEstilo(null);

            when(estiloDao.save(any(EstiloMusical.class))).thenReturn(savedEstilo);

            EstiloMusical result = estiloMusicalService.save(estilo);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            verify(estiloDao).save(estilo);
        }
    }

    @Nested
    @DisplayName("delete tests")
    class DeleteTests {

        @Test
        @DisplayName("delete_givenExistingId_deletesEstilo")
        void delete_givenExistingId_deletesEstilo() {
            doNothing().when(estiloDao).deleteById(anyLong());

            estiloMusicalService.delete(1L);

            verify(estiloDao).deleteById(1L);
        }
    }
}
