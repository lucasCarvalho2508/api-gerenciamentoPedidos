package com.lucasCarvalho2508.api_gerenciamentoPedidos.application;

import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.entity.Pedido;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.ItemCriadoEvento;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.PedidoCriadoEvento;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.repository.PedidoRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PedidoServiceTest {

    @Test
    void calculaValorTotalEPersiste() {
        PedidoRepository repository = mock(PedidoRepository.class);
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
        PedidoService service = new PedidoService(repository);

        Pedido pedido = service.registrar(new PedidoCriadoEvento(1001L, 42L, List.of(
                new ItemCriadoEvento("Teclado", 2, new BigDecimal("150.75")),
                new ItemCriadoEvento("Mouse", 1, new BigDecimal("89.90")))));

        assertEquals(new BigDecimal("391.40"), pedido.getValorTotal());
        assertEquals(42L, pedido.getIdCliente());
        verify(repository).save(any(Pedido.class));
    }

    @Test
    void rejeitaPedidoSemItens() {
        PedidoService service = new PedidoService(mock(PedidoRepository.class));
        assertThrows(IllegalArgumentException.class,
                () -> service.registrar(new PedidoCriadoEvento(1L, 1L, List.of())));
    }
}
