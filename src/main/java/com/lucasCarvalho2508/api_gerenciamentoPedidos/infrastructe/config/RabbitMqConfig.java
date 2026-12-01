package com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructe.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

@RequiredArgsConstructor
@Configuration
public class RabbitMqConfig {
public static final String ORDER_CREATED_QUEUE = "btg-pactual-order-created";

}
