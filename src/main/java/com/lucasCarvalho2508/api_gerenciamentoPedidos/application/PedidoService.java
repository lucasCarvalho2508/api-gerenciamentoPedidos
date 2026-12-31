package com.lucasCarvalho2508.api_gerenciamentoPedidos.application;

import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.entity.ItemPedido;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.entity.Pedido;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.ItemCriadoEvento;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.PedidoCriadoEvento;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.repository.PedidoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {

    private final PedidoRepository repository;

    public PedidoService(PedidoRepository repository) {
        this.repository = repository;
    }

    /** Converte o evento, calcula o total e persiste (idempotente pelo id). */
    public Pedido registrar(PedidoCriadoEvento evento) {
        validar(evento);
        List<ItemPedido> itens = evento.itens().stream()
                .map(i -> new ItemPedido(null, i.produto(), i.quantidade(), i.preco()))
                .toList();
        BigDecimal total = itens.stream()
                .map(i -> i.getPrecoUnitario().multiply(BigDecimal.valueOf(i.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return repository.save(new Pedido(evento.codigoPedido(), evento.codigoCliente(), total, itens));
    }

    public List<Pedido> listar() {
        return repository.findAll();
    }

    public Optional<Pedido> buscar(Long id) {
        return repository.findById(id);
    }

    public List<Pedido> listarPorCliente(Long idCliente) {
        return repository.findByIdCliente(idCliente);
    }

    private void validar(PedidoCriadoEvento evento) {
        if (evento == null || evento.codigoPedido() == null || evento.codigoCliente() == null
                || evento.itens() == null || evento.itens().isEmpty()) {
            throw new IllegalArgumentException("Pedido exige codigoPedido, codigoCliente e ao menos um item.");
        }
        for (ItemCriadoEvento item : evento.itens()) {
            if (item.produto() == null || item.produto().isBlank()
                    || item.quantidade() == null || item.quantidade() <= 0
                    || item.preco() == null || item.preco().signum() < 0) {
                throw new IllegalArgumentException("Item inválido: produto, quantidade > 0 e preco >= 0 são obrigatórios.");
            }
        }
    }
}
