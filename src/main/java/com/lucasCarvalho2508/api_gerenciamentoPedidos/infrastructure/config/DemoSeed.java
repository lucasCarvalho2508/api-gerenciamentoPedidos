package com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.config;

import com.lucasCarvalho2508.api_gerenciamentoPedidos.application.PedidoService;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.ItemCriadoEvento;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.PedidoCriadoEvento;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.repository.PedidoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seed de demonstração (DEMO_SEED=true): pedidos 1001–1003, todos fictícios.
 * Idempotente: só cria o que ainda não existe. Se o Mongo estiver fora do
 * ar na subida, registra o aviso e a API sobe mesmo assim (Swagger abre).
 */
@Component
@ConditionalOnProperty(name = "demo.seed", havingValue = "true")
public class DemoSeed implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DemoSeed.class);

    private final PedidoRepository repository;
    private final PedidoService service;

    public DemoSeed(PedidoRepository repository, PedidoService service) {
        this.repository = repository;
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<PedidoCriadoEvento> ficticios = List.of(
                new PedidoCriadoEvento(1001L, 42L, List.of(
                        new ItemCriadoEvento("Teclado (fictício)", 2, new BigDecimal("150.75")),
                        new ItemCriadoEvento("Mouse (fictício)", 1, new BigDecimal("89.90")))),
                new PedidoCriadoEvento(1002L, 42L, List.of(
                        new ItemCriadoEvento("Monitor (fictício)", 1, new BigDecimal("899.00")))),
                new PedidoCriadoEvento(1003L, 7L, List.of(
                        new ItemCriadoEvento("Cadeira (fictícia)", 1, new BigDecimal("649.90")),
                        new ItemCriadoEvento("Apoio de pé (fictício)", 2, new BigDecimal("79.90")))));
        try {
            for (PedidoCriadoEvento pedido : ficticios) {
                if (!repository.existsById(pedido.codigoPedido())) {
                    service.registrar(pedido);
                    logger.info("Seed demo: pedido fictício {} criado.", pedido.codigoPedido());
                }
            }
        } catch (Exception e) {
            logger.warn("Seed demo não aplicado (Mongo indisponível?): {}", e.getMessage());
        }
    }
}
