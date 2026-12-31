package com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.repository;

import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.entity.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PedidoRepository extends MongoRepository<Pedido, Long> {
    List<Pedido> findByIdCliente(Long idCliente);
}
