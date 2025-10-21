package com.mati.mati_lhala.service;

import com.mati.mati_lhala.model.Admin;
import com.mati.mati_lhala.repository.AdminRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

    class AdminServiceTest {

        @Mock
        private AdminRepository adminRepository;

        @InjectMocks
        private AdminService adminService;

        private Admin admin;

        @BeforeEach
        void setUp() {
            MockitoAnnotations.openMocks(this);
            admin = new Admin();
            admin.setId(1L);
            admin.setLogin("admin1");
            admin.setEmail("admin1@example.com");
            admin.setAtivo(true);
        }

        @Test
        void testFindAll() {
            when(adminRepository.findAll()).thenReturn(List.of(admin));
            List<Admin> result = adminService.findAll();
            assertEquals(1, result.size());
        }

        @Test
        void testFindById() {
            when(adminRepository.findById(1L)).thenReturn(Optional.of(admin));
            Optional<Admin> result = adminService.findById(1L);
            assertTrue(result.isPresent());
            assertEquals("admin1", result.get().getLogin());
        }

        @Test
        void testSave() {
            when(adminRepository.save(admin)).thenReturn(admin);
            Admin result = adminService.save(admin);
            assertEquals("admin1", result.getLogin());
        }

        @Test
        void testDeleteById() {
            adminService.deleteById(1L);
            verify(adminRepository).deleteById(1L);
        }

        @Test
        void testExistsByLogin() {
            when(adminRepository.existsByLogin("admin1")).thenReturn(true);
            assertTrue(adminService.existsByLogin("admin1"));
        }

        @Test
        void testExistsByEmail() {
            when(adminRepository.existsByEmail("admin1@example.com")).thenReturn(true);
            assertTrue(adminService.existsByEmail("admin1@example.com"));
        }

        @Test
        void testFindByLogin() {
            when(adminRepository.findByLogin("admin1")).thenReturn(Optional.of(admin));
            Optional<Admin> result = adminService.findByLogin("admin1");
            assertTrue(result.isPresent());
        }

        @Test
        void testFindAllActive() {
            when(adminRepository.findByAtivoTrue()).thenReturn(List.of(admin));
            List<Admin> result = adminService.findAllActive();
            assertEquals(1, result.size());
        }

        @Test
        void testDeactivateAdmin() {
            when(adminRepository.findById(1L)).thenReturn(Optional.of(admin));
            admin.setAtivo(false);
            when(adminRepository.save(admin)).thenReturn(admin);

            Admin result = adminService.deactivateAdmin(1L);
            assertFalse(result.isAtivo());
        }

        @Test
        void testActivateAdmin() {
            admin.setAtivo(false);
            when(adminRepository.findById(1L)).thenReturn(Optional.of(admin));
            admin.setAtivo(true);
            when(adminRepository.save(admin)).thenReturn(admin);

            Admin result = adminService.activateAdmin(1L);
            assertTrue(result.isAtivo());
        }

        @Test
        void testAutenticar_Sucesso() {
            when(adminRepository.findByLogin("admin1")).thenReturn(Optional.of(admin));
            admin.setSenha("123");
            boolean result = adminService.autenticar("admin1", "123");
            assertTrue(result);
        }

        @Test
        void testAutenticar_Falha() {
            when(adminRepository.findByLogin("admin1")).thenReturn(Optional.of(admin));
            admin.setSenha("123");
            boolean result = adminService.autenticar("admin1", "wrong");
            assertFalse(result);
        }
    }


