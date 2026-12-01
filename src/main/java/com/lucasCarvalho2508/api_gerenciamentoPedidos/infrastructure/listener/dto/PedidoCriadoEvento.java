package com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto;

import java.util.List;

public record PedidoCriadoEvento(Long codigoPedido,
                                 Long codigoCliente,
                                 List<ItemCriadoEvento> itens) {

}
