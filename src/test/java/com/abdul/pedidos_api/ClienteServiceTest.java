package com.abdul.pedidos_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abdul.pedidos_api.dto.ClienteRequestDTO;
import com.abdul.pedidos_api.dto.ClienteResponseDTO;
import com.abdul.pedidos_api.exception.EmailRepetidoException;
import com.abdul.pedidos_api.model.Cliente;
import com.abdul.pedidos_api.repository.ClienteRepository;
import com.abdul.pedidos_api.service.ClienteService;

@ExtendWith(MockitoExtension.class)
public class ClienteServiceTest {

    @Mock
    private ClienteRepository rep;

    @InjectMocks 
    private ClienteService service;

    @Test
    void crear_emailRepetido_lanzaExcepcion() {
        when(rep.existsByEmail("ana@mail.com")).thenReturn(true);

        ClienteRequestDTO dto = new ClienteRequestDTO();
        dto.setNombre("Ana");
        dto.setEmail("ana@mail.com");

        assertThrows(EmailRepetidoException.class, () -> service.crear(dto));

    }

    @Test
    void crear_emailNuevo_guardaYDevuelveCliente() {
    // 1. El repositorio falso dice que el email NO existe
    when(rep.existsByEmail("luis@mail.com")).thenReturn(false);

    // 2. Preparamos el cliente que "devolverá la base de datos" al guardar
    Cliente guardado = new Cliente();
    guardado.setId(1L);
    guardado.setNombre("Luis");
    guardado.setEmail("luis@mail.com");

    when(rep.save(any(Cliente.class))).thenReturn(guardado);

    // 3. El DTO que llega al service
    ClienteRequestDTO dto = new ClienteRequestDTO();
    dto.setNombre("Luis");
    dto.setEmail("luis@mail.com");

    // 4. Ejecutamos
    ClienteResponseDTO resultado = service.crear(dto);

    // 5. Verificamos
    assertEquals(1L, resultado.getId());
    assertEquals("Luis", resultado.getNombre());
}
}
