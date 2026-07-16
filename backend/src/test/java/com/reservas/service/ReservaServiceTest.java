package com.reservas.service;

import com.reservas.dto.ReservaRequest;
import com.reservas.dto.ReservaResponse;
import com.reservas.entity.Reserva;
import com.reservas.entity.Servicio;
import com.reservas.entity.Usuario;
import com.reservas.repository.ReservaRepository;
import com.reservas.repository.ServicioRepository;
import com.reservas.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private ReservaService reservaService;

    @Test
    void crearReserva_debeCrearUsuarioNuevo_yQuedarEnEstadoPendiente() {
        ReservaRequest request = new ReservaRequest();
        request.setNombre("Juan Perez");
        request.setTelefono("0999999999");
        request.setEmail("juan.perez@example.com");
        request.setIdServicio(1L);
        request.setFecha(LocalDate.now().plusDays(1));
        request.setHora(LocalTime.of(10, 0));

        Servicio servicio = new Servicio();
        servicio.setIdServicio(1L);
        servicio.setNombreServicio("Consulta general");

        when(usuarioRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setIdUsuario(10L);
            return usuario;
        });
        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> {
            Reserva reserva = invocation.getArgument(0);
            reserva.setIdReserva(100L);
            return reserva;
        });

        ReservaResponse response = reservaService.crearReserva(request);

        assertThat(response.getIdReserva()).isEqualTo(100L);
        assertThat(response.getEstado()).isEqualTo("Pendiente");
        assertThat(response.getNombreCliente()).isEqualTo("Juan Perez");
        assertThat(response.getNombreServicio()).isEqualTo("Consulta general");
    }

    @Test
    void confirmarReserva_debeCambiarElEstadoAConfirmada() {
        Usuario usuario = new Usuario("Ana Diaz", "0888888888", "ana.diaz@example.com");
        usuario.setIdUsuario(5L);

        Servicio servicio = new Servicio();
        servicio.setIdServicio(2L);
        servicio.setNombreServicio("Limpieza dental");

        Reserva reserva = new Reserva(usuario, servicio, LocalDate.now().plusDays(2), LocalTime.of(9, 30));
        reserva.setIdReserva(50L);
        reserva.setEstado("Pendiente");

        when(reservaRepository.findById(50L)).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReservaResponse response = reservaService.confirmarReserva(50L);

        assertThat(response.getEstado()).isEqualTo("Confirmada");
    }
}
