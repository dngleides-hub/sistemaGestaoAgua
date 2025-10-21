package com.mati.mati_lhala.service;

import com.mati.mati_lhala.model.Utente;
import com.mati.mati_lhala.repository.UtenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtenteServiceTest {

    @Mock
    private UtenteRepository utenteRepository;

    @InjectMocks
    private UtenteService utenteService;

    private Utente utente;

    @BeforeEach
    void setUp() {
        utente = new Utente();
        utente.setId(1L);
        utente.setNome("João Silva");
        utente.setLogin("joao123");
        //utente.setEmail("joao@test.com");
        utente.setSenha("senha123");
    }

    @Test
    void findAll_DeveRetornarTodosUtentes() {
        List<Utente> utentes = Arrays.asList(utente);
        when(utenteRepository.findAll()).thenReturn(utentes);

        List<Utente> resultado = utenteService.findAll();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("João Silva", resultado.get(0).getNome());
        verify(utenteRepository, times(1)).findAll();
    }

    @Test
    void findById_QuandoExiste_DeveRetornarUtente() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(utente));

        Optional<Utente> resultado = utenteService.findById(1L);

        assertTrue(resultado.isPresent());
        assertEquals("João Silva", resultado.get().getNome());
        verify(utenteRepository, times(1)).findById(1L);
    }

    @Test
    void save_DeveSalvarUtente() {
        when(utenteRepository.save(any(Utente.class))).thenReturn(utente);

        Utente resultado = utenteService.save(utente);

        assertNotNull(resultado);
        assertEquals("João Silva", resultado.getNome());
        verify(utenteRepository, times(1)).save(utente);
    }

    @Test
    void deleteById_DeveDeletarUtente() {
        doNothing().when(utenteRepository).deleteById(1L);

        utenteService.deleteById(1L);

        verify(utenteRepository, times(1)).deleteById(1L);
    }

    @Test
    void findByLogin_QuandoExiste_DeveRetornarUtente() {
        when(utenteRepository.findByLogin("joao123")).thenReturn(Optional.of(utente));

        Optional<Utente> resultado = utenteService.findByLogin("joao123");

        assertTrue(resultado.isPresent());
        assertEquals("joao123", resultado.get().getLogin());
        verify(utenteRepository, times(1)).findByLogin("joao123");
    }

    @Test
    void autenticar_ComCredenciaisValidas_DeveRetornarTrue() {
        when(utenteRepository.findByLogin("joao123")).thenReturn(Optional.of(utente));

        boolean resultado = utenteService.autenticar("joao123", "senha123");

        assertTrue(resultado);
        verify(utenteRepository, times(1)).findByLogin("joao123");
    }

    @Test
    void autenticar_ComSenhaInvalida_DeveRetornarFalse() {
        when(utenteRepository.findByLogin("joao123")).thenReturn(Optional.of(utente));

        boolean resultado = utenteService.autenticar("joao123", "senhaErrada");

        assertFalse(resultado);
        verify(utenteRepository, times(1)).findByLogin("joao123");
    }

    @Test
    void autenticar_ComLoginInvalido_DeveRetornarFalse() {
        when(utenteRepository.findByLogin("naoExiste")).thenReturn(Optional.empty());

        boolean resultado = utenteService.autenticar("naoExiste", "senha123");

        assertFalse(resultado);
        verify(utenteRepository, times(1)).findByLogin("naoExiste");
    }
}
