package com.lucasCarvalho2508.api_gerenciamentoPedidos.api;

import com.lucasCarvalho2508.api_gerenciamentoPedidos.application.PedidoService;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.entity.Pedido;
import com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.listener.dto.PedidoCriadoEvento;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "Pedidos recebidos via RabbitMQ e persistidos no MongoDB")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todos os pedidos")
    public ResponseEntity<?> listar() {
        try {
            return ResponseEntity.ok(service.listar());
        } catch (DataAccessException e) {
            return mongoIndisponivel();
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido pelo código")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        try {
            return service.buscar(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("erro", "Pedido " + id + " não encontrado.")));
        } catch (DataAccessException e) {
            return mongoIndisponivel();
        }
    }

    @GetMapping("/cliente/{idCliente}")
    @Operation(summary = "Listar pedidos de um cliente")
    public ResponseEntity<?> porCliente(@PathVariable Long idCliente) {
        try {
            return ResponseEntity.ok(service.listarPorCliente(idCliente));
        } catch (DataAccessException e) {
            return mongoIndisponivel();
        }
    }

    @PostMapping
    @Operation(summary = "Registrar pedido (mesmo contrato do evento RabbitMQ; útil para testar pelo Swagger)")
    public ResponseEntity<?> registrar(@RequestBody PedidoCriadoEvento evento) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(evento));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        } catch (DataAccessException e) {
            return mongoIndisponivel();
        }
    }

    private ResponseEntity<Map<String, String>> mongoIndisponivel() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("erro", "MongoDB indisponível no momento. A API está no ar; tente de novo em instantes."));
    }
}
