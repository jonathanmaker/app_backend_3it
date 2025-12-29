package com.it.app.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.it.app.models.entity.EstiloMusical;
import com.it.app.models.services.IEstiloMusicalService;

@WebMvcTest(EstiloMusicalRestController.class)
class EstiloMusicalRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IEstiloMusicalService estiloMusicalService;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("GET /musica/estilo tests")
    class GetAllEstilosTests {

        @Test
        @DisplayName("index_givenExistingEstilos_returnsAllEstilos")
        void index_givenExistingEstilos_returnsAllEstilos() throws Exception {
            EstiloMusical estilo1 = new EstiloMusical();
            estilo1.setId(1L);
            estilo1.setEstilo("rock");

            EstiloMusical estilo2 = new EstiloMusical();
            estilo2.setId(2L);
            estilo2.setEstilo("pop");

            when(estiloMusicalService.findAll()).thenReturn(Arrays.asList(estilo1, estilo2));

            mockMvc.perform(get("/musica/estilo"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].estilo").value("rock"))
                    .andExpect(jsonPath("$[1].estilo").value("pop"));
        }

        @Test
        @DisplayName("index_givenNoEstilos_returnsEmptyList")
        void index_givenNoEstilos_returnsEmptyList() throws Exception {
            when(estiloMusicalService.findAll()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/musica/estilo"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /musica/estilo/{id} tests")
    class GetEstiloByIdTests {

        @Test
        @DisplayName("show_givenExistingId_returnsEstilo")
        void show_givenExistingId_returnsEstilo() throws Exception {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setId(1L);
            estilo.setEstilo("salsa");

            when(estiloMusicalService.findById(1L)).thenReturn(estilo);

            mockMvc.perform(get("/musica/estilo/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estilo").value("salsa"));
        }

        @Test
        @DisplayName("show_givenNonExistingId_returnsNull")
        void show_givenNonExistingId_returnsNull() throws Exception {
            when(estiloMusicalService.findById(anyLong())).thenReturn(null);

            mockMvc.perform(get("/musica/estilo/999"))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("POST /musica/estilo tests")
    class CreateEstiloTests {

        @Test
        @DisplayName("create_givenValidEstilo_createsAndReturnsEstilo")
        void create_givenValidEstilo_createsAndReturnsEstilo() throws Exception {
            EstiloMusical estilo = new EstiloMusical();
            estilo.setEstilo("cumbia");

            EstiloMusical savedEstilo = new EstiloMusical();
            savedEstilo.setId(1L);
            savedEstilo.setEstilo("cumbia");

            when(estiloMusicalService.save(any(EstiloMusical.class))).thenReturn(savedEstilo);

            mockMvc.perform(post("/musica/estilo")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estilo)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.estilo").value("cumbia"));
        }
    }
}
