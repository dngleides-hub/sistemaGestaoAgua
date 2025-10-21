package com.mati.mati_lhala.controller;

import com.mati.mati_lhala.model.Admin;
import com.mati.mati_lhala.service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminControllerTest {

    @Mock
    private AdminService adminService;

    @InjectMocks
    private AdminController adminController;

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
    void testGetAllAdmins() {
        when(adminService.findAll()).thenReturn(List.of(admin));
        List<Admin> result = adminController.getAllAdmins();
        assertEquals(1, result.size());
        verify(adminService).findAll();
    }

    @Test
    void testGetAdminById_Found() {
        when(adminService.findById(1L)).thenReturn(Optional.of(admin));
        ResponseEntity<Admin> response = adminController.getAdminById(1L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(admin, response.getBody());
    }

    @Test
    void testGetAdminById_NotFound() {
        when(adminService.findById(1L)).thenReturn(Optional.empty());
        ResponseEntity<Admin> response = adminController.getAdminById(1L);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testCreateAdmin_LoginExists() {
        when(adminService.existsByLogin(admin.getLogin())).thenReturn(true);
        ResponseEntity<?> response = adminController.createAdmin(admin);
        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Login já está em uso", response.getBody());
    }

    @Test
    void testCreateAdmin_EmailExists() {
        when(adminService.existsByLogin(admin.getLogin())).thenReturn(false);
        when(adminService.existsByEmail(admin.getEmail())).thenReturn(true);
        ResponseEntity<?> response = adminController.createAdmin(admin);
        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Email já está em uso", response.getBody());
    }

    @Test
    void testCreateAdmin_Success() {
        when(adminService.existsByLogin(admin.getLogin())).thenReturn(false);
        when(adminService.existsByEmail(admin.getEmail())).thenReturn(false);
        when(adminService.save(admin)).thenReturn(admin);
        ResponseEntity<?> response = adminController.createAdmin(admin);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(admin, response.getBody());
    }

    @Test
    void testUpdateAdmin_NotFound() {
        when(adminService.findById(1L)).thenReturn(Optional.empty());
        ResponseEntity<?> response = adminController.updateAdmin(1L, admin);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testUpdateAdmin_LoginConflict() {
        Admin otherAdmin = new Admin();
        otherAdmin.setId(2L);
        otherAdmin.setLogin("admin1");

        when(adminService.findById(1L)).thenReturn(Optional.of(admin));
        when(adminService.findByLogin("admin1")).thenReturn(Optional.of(otherAdmin));

        ResponseEntity<?> response = adminController.updateAdmin(1L, admin);
        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Login já está em uso por outro admin", response.getBody());
    }

    @Test
    void testUpdateAdmin_Success() {
        when(adminService.findById(1L)).thenReturn(Optional.of(admin));
        when(adminService.findByLogin("admin1")).thenReturn(Optional.of(admin));
        when(adminService.save(admin)).thenReturn(admin);

        ResponseEntity<?> response = adminController.updateAdmin(1L, admin);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(admin, response.getBody());
    }

    @Test
    void testDeleteAdmin_NotFound() {
        when(adminService.findById(1L)).thenReturn(Optional.empty());
        ResponseEntity<Void> response = adminController.deleteAdmin(1L);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testDeleteAdmin_Success() {
        when(adminService.findById(1L)).thenReturn(Optional.of(admin));
        ResponseEntity<Void> response = adminController.deleteAdmin(1L);
        assertEquals(200, response.getStatusCodeValue());
        verify(adminService).deleteById(1L);
    }

    @Test
    void testDeactivateAdmin_NotFound() {
        when(adminService.deactivateAdmin(1L)).thenReturn(null);
        ResponseEntity<Admin> response = adminController.deactivateAdmin(1L);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testDeactivateAdmin_Success() {
        when(adminService.deactivateAdmin(1L)).thenReturn(admin);
        ResponseEntity<Admin> response = adminController.deactivateAdmin(1L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(admin, response.getBody());
    }

    @Test
    void testActivateAdmin_NotFound() {
        when(adminService.activateAdmin(1L)).thenReturn(null);
        ResponseEntity<Admin> response = adminController.activateAdmin(1L);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testActivateAdmin_Success() {
        when(adminService.activateAdmin(1L)).thenReturn(admin);
        ResponseEntity<Admin> response = adminController.activateAdmin(1L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(admin, response.getBody());
    }

    @Test
    void testAutenticar() {
        AdminController.LoginRequest loginRequest = new AdminController.LoginRequest();
        loginRequest.setLogin("admin1");
        loginRequest.setSenha("123");

        when(adminService.autenticar("admin1", "123")).thenReturn(true);
        ResponseEntity<Boolean> response = adminController.autenticar(loginRequest);
        assertTrue(response.getBody());
    }

    @Test
    void testGetAdminByLogin_Found() {
        when(adminService.findByLogin("admin1")).thenReturn(Optional.of(admin));
        ResponseEntity<Admin> response = adminController.getAdminByLogin("admin1");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(admin, response.getBody());
    }

    @Test
    void testGetAdminByLogin_NotFound() {
        when(adminService.findByLogin("admin1")).thenReturn(Optional.empty());
        ResponseEntity<Admin> response = adminController.getAdminByLogin("admin1");
        assertEquals(404, response.getStatusCodeValue());
    }
}
