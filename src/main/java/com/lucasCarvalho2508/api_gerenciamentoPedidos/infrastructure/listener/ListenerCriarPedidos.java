package com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.PedidoCriadoEvento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import static com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.config.RabbitMqConfig.ORDER_CREATED_QUEUE;

@Component
public class ListenerCriarPedidos {

    private final Logger logger = LoggerFactory.getLogger(ListenerCriarPedidos.class);

    @RabbitListener(queues = ORDER_CREATED_QUEUE)
    public void ListenerCriarPedidos(Message<PedidoCriadoEvento> message) {
        logger.info("Message consumed: {}", message);

    }
}
