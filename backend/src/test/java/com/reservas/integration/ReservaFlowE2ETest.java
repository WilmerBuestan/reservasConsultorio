package com.reservas.integration;

import com.reservas.dto.ReservaRequest;
import com.reservas.dto.ReservaResponse;
import com.reservas.entity.Servicio;
import com.reservas.repository.ServicioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba end-to-end: levanta el contexto de Spring completo (controller -> service ->
 * repository -> base de datos H2 en memoria) y golpea la API real por HTTP, tal como
 * lo haria el frontend.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ReservaFlowE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ServicioRepository servicioRepository;

    private Long idServicio;

    @BeforeEach
    void crearServicioBase() {
        Servicio servicio = new Servicio();
        servicio.setNombreServicio("Consulta general");
        servicio.setPrecio(20);
        servicio.setDescripcion("Consulta medica general");
        servicio.setDuracionMinutos(30);
        servicio.setActivo(true);
        idServicio = servicioRepository.save(servicio).getIdServicio();
    }

    @Test
    void flujoCompleto_crearReserva_yConsultarlaPorId() {
        ReservaRequest request = new ReservaRequest();
        request.setNombre("Maria Lopez");
        request.setTelefono("0991234567");
        request.setEmail("maria.lopez@example.com");
        request.setIdServicio(idServicio);
        request.setFecha(LocalDate.now().plusDays(3));
        request.setHora(LocalTime.of(11, 0));
        request.setObservaciones("Primera visita");

        String url = "http://localhost:" + port + "/api/reservas";
        ResponseEntity<ReservaResponse> creacion = restTemplate.postForEntity(url, request, ReservaResponse.class);

        assertThat(creacion.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(creacion.getBody()).isNotNull();
        assertThat(creacion.getBody().getEstado()).isEqualTo("Pendiente");
        Long idReserva = creacion.getBody().getIdReserva();

        ResponseEntity<ReservaResponse> consulta =
                restTemplate.getForEntity(url + "/" + idReserva, ReservaResponse.class);

        assertThat(consulta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(consulta.getBody().getNombreCliente()).isEqualTo("Maria Lopez");
        assertThat(consulta.getBody().getNombreServicio()).isEqualTo("Consulta general");
    }
}
