package com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener;

import com.lucasCarvalho2508.api_gerenciamentoPedidos.application.PedidoService;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.PedidoCriadoEvento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import static com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.config.RabbitMqConfig.ORDER_CREATED_QUEUE;

@Component
public class ListenerCriarPedidos {

    private static final Logger logger = LoggerFactory.getLogger(ListenerCriarPedidos.class);

    private final PedidoService service;

    public ListenerCriarPedidos(PedidoService service) {
        this.service = service;
    }

    @RabbitListener(queues = ORDER_CREATED_QUEUE)
    public void consumir(Message<PedidoCriadoEvento> message) {
        PedidoCriadoEvento evento = message.getPayload();
        try {
            service.registrar(evento);
            logger.info("Pedido {} persistido no MongoDB.", evento.codigoPedido());
        } catch (Exception e) {
            // Sem DLQ ainda: registra o erro e rejeita sem requeue para não
            // travar a fila numa mensagem venenosa. Limite documentado no README.
            logger.error("Falha ao persistir pedido {}: {}", evento.codigoPedido(), e.getMessage());
            throw new AmqpRejectAndDontRequeueException(e);
        }
    }
}
