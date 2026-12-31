package com.lucasCarvalho2508.api_gerenciamentoPedidos.infrastructure.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "pedidos")
public class Pedido {

    @Id
    private Long id;
    @Indexed(name = "idx_id_cliente")
    private Long idCliente;
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valorTotal;
    private List<ItemPedido> itens;
}
