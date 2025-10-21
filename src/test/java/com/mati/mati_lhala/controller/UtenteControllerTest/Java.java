package com.mati.mati_lhala.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mati.mati_lhala.dto.LoginRequest;
import com.mati.mati_lhala.model.Utente;
import com.mati.mati_lhala.service.UtenteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UtenteControllerTest {

    @Mock
    private UtenteService utenteService;

    @InjectMocks
    private UtenteController utenteController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Utente utente;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(utenteController).build();
        objectMapper = new ObjectMapper();

        utente = new Utente();
        utente.setId(1L);
        utente.setNome("João Silva");
        utente.setLogin("joao123");
//        utente.setEmail("joao@test.com");
    }

    @Test
    void getAllUtentes_DeveRetornarListaDeUtentes() throws Exception {
        List<Utente> utentes = Arrays.asList(utente);
        when(utenteService.findAll()).thenReturn(utentes);

        mockMvc.perform(get("/api/utentes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("João Silva"));

        verify(utenteService, times(1)).findAll();
    }

    @Test
    void getUtenteById_QuandoExiste_DeveRetornarUtente() throws Exception {
        when(utenteService.findById(1L)).thenReturn(Optional.of(utente));

        mockMvc.perform(get("/api/utentes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(utenteService, times(1)).findById(1L);
    }

    @Test
    void getUtenteById_QuandoNaoExiste_DeveRetornar404() throws Exception {
        when(utenteService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/utentes/999"))
                .andExpect(status().isNotFound());

        verify(utenteService, times(1)).findById(999L);
    }

    @Test
    void createUtente_DeveCriarUtente() throws Exception {
        when(utenteService.save(any(Utente.class))).thenReturn(utente);

        mockMvc.perform(post("/api/utentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(utente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(utenteService, times(1)).save(any(Utente.class));
    }

    @Test
    void updateUtente_QuandoExiste_DeveAtualizarUtente() throws Exception {
        when(utenteService.findById(1L)).thenReturn(Optional.of(utente));
        when(utenteService.save(any(Utente.class))).thenReturn(utente);

        mockMvc.perform(put("/api/utentes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(utente)))
                .andExpect(status().isOk());

        verify(utenteService, times(1)).save(any(Utente.class));
    }

    @Test
    void updateUtente_QuandoNaoExiste_DeveRetornar404() throws Exception {
        when(utenteService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/utentes/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(utente)))
                .andExpect(status().isNotFound());

        verify(utenteService, never()).save(any(Utente.class));
    }

    @Test
    void deleteUtente_QuandoExiste_DeveDeletarUtente() throws Exception {
        when(utenteService.findById(1L)).thenReturn(Optional.of(utente));
        doNothing().when(utenteService).deleteById(1L);

        mockMvc.perform(delete("/api/utentes/1"))
                .andExpect(status().isOk());

        verify(utenteService, times(1)).deleteById(1L);
    }

    @Test
    void deleteUtente_QuandoNaoExiste_DeveRetornar404() throws Exception {
        when(utenteService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/utentes/999"))
                .andExpect(status().isNotFound());

        verify(utenteService, never()).deleteById(anyLong());
    }

    @Test
    void autenticar_QuandoCredenciaisValidas_DeveRetornarTrue() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setLogin("joao123");
        loginRequest.setSenha("senha123");

        when(utenteService.autenticar("joao123", "senha123")).thenReturn(true);

        mockMvc.perform(post("/api/utentes/autenticar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(utenteService, times(1)).autenticar("joao123", "senha123");
    }

    @Test
    void getUtentePorLogin_QuandoExiste_DeveRetornarUtente() throws Exception {
        when(utenteService.findByLogin("joao123")).thenReturn(Optional.of(utente));

        mockMvc.perform(get("/api/utentes/login/joao123"))
                .andExpect(status().isOk());

        verify(utenteService, times(1)).findByLogin("joao123");
    }
}

