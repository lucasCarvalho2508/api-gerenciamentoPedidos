package com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto;

import java.math.BigDecimal;

public record ItemCriadoEvento(String produto,
                               Integer quantidade,
                               BigDecimal preco) {
}
