package com.abdul.pedidos_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abdul.pedidos_api.dto.PedidoRequestDTO;
import com.abdul.pedidos_api.exception.ClienteConPedidosException;
import com.abdul.pedidos_api.exception.ClienteInexistenteException;
import com.abdul.pedidos_api.exception.EstadoInvalidoException;
import com.abdul.pedidos_api.model.Cliente;
import com.abdul.pedidos_api.model.EstadoPedido;
import com.abdul.pedidos_api.model.Pedido;
import com.abdul.pedidos_api.repository.ClienteRepository;
import com.abdul.pedidos_api.repository.PedidoRepository;
import com.abdul.pedidos_api.service.PedidoService;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRep;

    @Mock
    private ClienteRepository clienteRep;

    @InjectMocks
    private PedidoService service;

    @Test
    void pagar_pedidoPendiente_cambiaAPagado() {
        Cliente cliente = new Cliente();
        cliente.setNombre("Ana");
        cliente.setId(1L);

        Pedido pedido = new Pedido();
        pedido.setId(10L);
        pedido.setCliente(cliente);
        pedido.setEstado(EstadoPedido.PENDIENTE);

        when(pedidoRep.findById(10L)).thenReturn(Optional.of(pedido));
        when(pedidoRep.save(any(Pedido.class))).thenReturn(pedido);

        service.pagar(10L);

        assertEquals(EstadoPedido.PAGADO, pedido.getEstado());

        verify(pedidoRep).save(pedido);
    }

    @Test 
    void pagar_pedidoNoPendiente_lanzaExcepcion(){
        Cliente cliente = new Cliente();
        cliente.setNombre("Juan");
        cliente.setId(3L);

        Pedido pedido = new Pedido();
        pedido.setEstado(EstadoPedido.PAGADO);
        pedido.setCliente(cliente);
        pedido.setId(6L);

        when(pedidoRep.findById(6L)).thenReturn(Optional.of(pedido));

        assertThrows(EstadoInvalidoException.class, ()->service.pagar(6L));

        verify(pedidoRep,never()).save(any(Pedido.class));
    }

    @Test 
    void enviar_pedidoPagado_cambiaAEnviado(){
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Alan");

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setId(2L);
        pedido.setEstado(EstadoPedido.PAGADO);

        when(pedidoRep.findById(2L)).thenReturn(Optional.of(pedido));

        when(pedidoRep.save(any(Pedido.class))).thenReturn(pedido);

        service.enviar(2L);

        assertEquals(EstadoPedido.ENVIADO, pedido.getEstado());

        verify(pedidoRep).save(pedido);
    }

    @Test
    void cancelar_pedidoEnviado_lanzaExcepcion(){
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Alan");

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setId(2L);
        pedido.setEstado(EstadoPedido.ENVIADO);

        when(pedidoRep.findById(2L)).thenReturn(Optional.of(pedido));

        assertThrows(EstadoInvalidoException.class, ()->service.cancelar(2L));

        verify(pedidoRep,never()).save(any(Pedido.class));
    }

    @Test
    void cancelar_pedidoPendiente_cambiaACancelado(){
        Cliente cliente = new Cliente();
        cliente.setNombre("luis");
        cliente.setId(2L);

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setId(5L);

        when(pedidoRep.findById(5L)).thenReturn(Optional.of(pedido));
        when(pedidoRep.save(any(Pedido.class))).thenReturn(pedido);

        service.cancelar(5L);

        assertEquals(EstadoPedido.CANCELADO, pedido.getEstado());

        verify(pedidoRep).save(pedido);
    }

    @Test 
    void crear_clienteInexistente_lanzaExcepcion(){
        when(clienteRep.findById(99L)).thenReturn(Optional.empty());

        PedidoRequestDTO dto = new PedidoRequestDTO();
        dto.setClienteId(99L);
        dto.setTotal(100);

        assertThrows(ClienteInexistenteException.class, ()->service.crear(dto));

        verify(pedidoRep, never()).save(any(Pedido.class));
    }
    

}
