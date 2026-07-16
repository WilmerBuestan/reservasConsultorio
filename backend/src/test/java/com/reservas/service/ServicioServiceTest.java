package com.reservas.service;

import com.reservas.dto.ServicioRequest;
import com.reservas.dto.ServicioResponse;
import com.reservas.entity.Servicio;
import com.reservas.repository.ServicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private ServicioService servicioService;

    @Test
    void crearServicio_debeGuardarYRetornarLosDatosDelRequest() {
        ServicioRequest request = new ServicioRequest();
        request.setNombreServicio("Consulta general");
        request.setPrecio(20);
        request.setDescripcion("Consulta medica general");
        request.setDuracionMinutos(30);
        request.setActivo(true);

        Servicio servicioGuardado = new Servicio();
        servicioGuardado.setIdServicio(1L);
        servicioGuardado.setNombreServicio(request.getNombreServicio());
        servicioGuardado.setPrecio(request.getPrecio());
        servicioGuardado.setDescripcion(request.getDescripcion());
        servicioGuardado.setDuracionMinutos(request.getDuracionMinutos());
        servicioGuardado.setActivo(request.getActivo());

        when(servicioRepository.save(any(Servicio.class))).thenReturn(servicioGuardado);

        ServicioResponse response = servicioService.crearServicio(request);

        assertThat(response.getIdServicio()).isEqualTo(1L);
        assertThat(response.getNombreServicio()).isEqualTo("Consulta general");
        assertThat(response.getPrecio()).isEqualTo(20);
        assertThat(response.getDuracionMinutos()).isEqualTo(30);
        assertThat(response.getActivo()).isTrue();
    }

    @Test
    void actualizarServicio_debeLanzarExcepcion_cuandoNoExiste() {
        ServicioRequest request = new ServicioRequest();
        request.setNombreServicio("Servicio inexistente");

        when(servicioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> servicioService.actualizarServicio(99L, request));
    }
}
