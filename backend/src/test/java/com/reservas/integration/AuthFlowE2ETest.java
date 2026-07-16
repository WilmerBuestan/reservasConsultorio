package com.reservas.integration;

import com.reservas.dto.LoginRequest;
import com.reservas.dto.LoginResponse;
import com.reservas.entity.Usuario;
import com.reservas.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba end-to-end: crea un usuario administrador real en la base H2, y verifica
 * el flujo completo de login por HTTP contra la API real (sin mocks).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthFlowE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void crearUsuarioAdministrador() {
        usuarioRepository.deleteAll();
        Usuario admin = new Usuario("Admin Test", "0987654321", "admin.e2e@example.com", Usuario.Rol.ADMINISTRADOR);
        admin.setPassword(passwordEncoder.encode("password123"));
        usuarioRepository.save(admin);
    }

    @Test
    void login_conCredencialesValidas_debeRetornarToken() {
        LoginRequest request = new LoginRequest("admin.e2e@example.com", "password123");

        String url = "http://localhost:" + port + "/api/auth/login";
        ResponseEntity<LoginResponse> respuesta = restTemplate.postForEntity(url, request, LoginResponse.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().getToken()).isNotBlank();
        assertThat(respuesta.getBody().getEmail()).isEqualTo("admin.e2e@example.com");
    }

    @Test
    void login_conPasswordIncorrecta_debeRetornarBadRequest() {
        LoginRequest request = new LoginRequest("admin.e2e@example.com", "password-incorrecta");

        String url = "http://localhost:" + port + "/api/auth/login";
        ResponseEntity<String> respuesta = restTemplate.postForEntity(url, request, String.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
