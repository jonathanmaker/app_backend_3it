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
import com.it.app.models.entity.Cliente;
import com.it.app.models.services.IClienteService;

@WebMvcTest(ClienteRestController.class)
class ClienteRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IClienteService clienteService;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("GET /api/clientes tests")
    class GetAllClientesTests {

        @Test
        @DisplayName("index_givenExistingClientes_returnsAllClientes")
        void index_givenExistingClientes_returnsAllClientes() throws Exception {
            Cliente cliente1 = new Cliente();
            cliente1.setId(1L);
            cliente1.setCorreo("test1@example.com");
            cliente1.setMusica("rock");

            Cliente cliente2 = new Cliente();
            cliente2.setId(2L);
            cliente2.setCorreo("test2@example.com");
            cliente2.setMusica("pop");

            when(clienteService.findAll()).thenReturn(Arrays.asList(cliente1, cliente2));

            mockMvc.perform(get("/api/clientes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].correo").value("test1@example.com"))
                    .andExpect(jsonPath("$[1].correo").value("test2@example.com"));
        }

        @Test
        @DisplayName("index_givenNoClientes_returnsEmptyList")
        void index_givenNoClientes_returnsEmptyList() throws Exception {
            when(clienteService.findAll()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/clientes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /api/clientes/{id} tests")
    class GetClienteByIdTests {

        @Test
        @DisplayName("show_givenExistingId_returnsCliente")
        void show_givenExistingId_returnsCliente() throws Exception {
            Cliente cliente = new Cliente();
            cliente.setId(1L);
            cliente.setCorreo("test@example.com");
            cliente.setMusica("salsa");

            when(clienteService.findById(1L)).thenReturn(cliente);

            mockMvc.perform(get("/api/clientes/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.correo").value("test@example.com"))
                    .andExpect(jsonPath("$.musica").value("salsa"));
        }

        @Test
        @DisplayName("show_givenNonExistingId_returnsNull")
        void show_givenNonExistingId_returnsNull() throws Exception {
            when(clienteService.findById(anyLong())).thenReturn(null);

            mockMvc.perform(get("/api/clientes/999"))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("POST /api/clientes tests")
    class CreateClienteTests {

        @Test
        @DisplayName("create_givenValidCliente_createsAndReturnsCliente")
        void create_givenValidCliente_createsAndReturnsCliente() throws Exception {
            Cliente cliente = new Cliente();
            cliente.setCorreo("new@example.com");
            cliente.setMusica("cumbia");

            Cliente savedCliente = new Cliente();
            savedCliente.setId(1L);
            savedCliente.setCorreo("new@example.com");
            savedCliente.setMusica("cumbia");

            when(clienteService.save(any(Cliente.class))).thenReturn(savedCliente);

            mockMvc.perform(post("/api/clientes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(cliente)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.correo").value("new@example.com"))
                    .andExpect(jsonPath("$.musica").value("cumbia"));
        }
    }
}
