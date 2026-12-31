# API de Gerenciamento de Pedidos

API desenvolvida com Java 21 e Spring Boot para processar eventos de pedidos criados enviados pelo RabbitMQ e preparar os dados para armazenamento no MongoDB.

> Estado atual: o listener consome o evento, calcula o valor total e persiste no MongoDB; a consulta é via REST com Swagger (`/swagger-ui.html`). Demonstração de portfólio: dados fictícios via `DEMO_SEED=true`.

## Tecnologias

- Java 21
- Spring Boot 4.2
- Spring AMQP / RabbitMQ
- Spring Data MongoDB
- MongoDB
- Maven
- Docker Compose
- Lombok

## Como funciona

O fluxo da aplicação é:

1. Um produtor publica uma mensagem na fila `btg-pactual-order-created`.
2. O listener `ListenerCriarPedidos` recebe o evento.
3. A mensagem é convertida para `PedidoCriadoEvento`.
4. O conteúdo da mensagem é registrado nos logs da aplicação.

A RabbitMQ está configurado com o conversor `JacksonJsonMessageConverter`, permitindo JSON como formato da mensagem.

## Pré-requisitos

- Docker Desktop
- Java 21
- Maven 3.9 ou superior

O Maven Wrapper já está incluído no projeto, portanto não é obrigatório instalar o Maven.

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/
│   │   └── com/lucasCarvalho2508/api_gerenciamentoPedidos/
│   │       ├── ApiGerenciamentoPedidosApplication.java
│   │       └── infrastructure/
│   │           ├── config/
│   │           │   └── RabbitMqConfig.java
│   │           ├── entity/
│   │           │   ├── Pedido.java
│   │           │   └── ItemPedido.java
│   │           ├── listener/
│   │           │   ├── ListenerCriarPedidos.java
│   │           │   └── dto/
│   │           └── local/
│   │               └── docker-compose.yaml
│   └── resources/
│       └── application.yaml
└── test/
```

## Executando com Docker

Na raiz do projeto, inicie MongoDB e RabbitMQ:

```powershell
docker compose -f src/main/java/com/lucasCarvalho2508/api_gerenciamentoPedidos/infrastructure/local/docker-compose.yaml up -d
```

Serviços disponíveis:

| Serviço | Endereço | Credenciais |
|---|---|---|
| RabbitMQ AMQP | `localhost:5672` | `guest` / `guest` |
| RabbitMQ Management | <http://localhost:15672> | `guest` / `guest` |
| MongoDB | `localhost:27017` | `admin` / `123` |

Para interromper os containers:

```powershell
docker compose -f src/main/java/com/lucasCarvalho2508/api_gerenciamentoPedidos/infrastructure/local/docker-compose.yaml down
```

## Executando a API

Com Java 21 instalado e os containers em execução:

```powershell
.\mvnw.cmd spring-boot:run
```

Como alternativa:

```powershell
.\mvnw.cmd clean package
java -jar target\api-gerenciamentoPedidos-0.0.1-SNAPSHOT.jar
```

Por padrão, o Spring Boot inicia na porta `8080`.

## Configuração do MongoDB

As configurações locais estão no arquivo `docker-compose.yaml`, mas ainda não foram adicionadas ao `application.yaml`.

Para usar o MongoDB protegido do Docker Compose, execute a aplicação com:

```powershell
$env:SPRING_DATA_MONGODB_URI="mongodb://admin:123@localhost:27017/admin?authSource=admin"
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
SPRING_DATA_MONGODB_URI='mongodb://admin:123@localhost:27017/admin?authSource=admin' ./mvnw spring-boot:run
```

Variáveis usadas pela integração RabbitMQ:

```text
SPRING_RABBITMQ_HOST=localhost
SPRING_RABBITMQ_PORT=5672
SPRING_RABBITMQ_USERNAME=guest
SPRING_RABBITMQ_PASSWORD=guest
```

## Fila RabbitMQ

Nome da fila:

```text
btg-pactual-order-created
```

A fila é criada automaticamente pela aplicação por meio de `RabbitMqConfig`.

### Contrato da mensagem

Exemplo de payload enviado à fila:

```json
{
  "codigoPedido": 1001,
  "codigoCliente": 42,
  "itens": [
    {
      "produto": "Teclado",
      "quantidade": 2,
      "preco": 150.75
    },
    {
      "produto": "Mouse",
      "quantidade": 1,
      "preco": 89.90
    }
  ]
}
```

Campos esperados:

| Campo | Tipo | Descrição |
|---|---|---|
| `codigoPedido` | número inteiro longo | Identificador do pedido |
| `codigoCliente` | número inteiro longo | Identificador do cliente |
| `itens` | lista | Produtos incluídos no pedido |
| `itens[].produto` | texto | Nome do produto |
| `itens[].quantidade` | número inteiro | Quantidade do item |
| `itens[].preco` | decimal | Preço unitário |

### Publicando uma mensagem pelo painel

1. Acesse <http://localhost:15672>.
2. Entre com `guest` e `guest`.
3. Abra a seção **Queues and Streams**.
4. Selecione `btg-pactual-order-created`.
5. Na seção **Publish message**, informe:
   - **Payload**: o JSON do exemplo acima.
   - **Payload encoding**: `string`.
   - **Properties**: `content_type = application/json`.
6. Clique em **Publish message**.

Depois, consulte o terminal da aplicação. O listener deve registrar uma linha semelhante a:

```text
Message consumed: GenericMessage [payload=PedidoCriadoEvento(...), headers=...]
```

## Modelos MongoDB

### Pedido

Coleção: `pedidos`

```json
{
  "id": 1001,
  "idCliente": 42,
  "valorTotal": 391.40,
  "itens": [
    {
      "id": null,
      "produto": "Teclado",
      "quantidade": 2,
      "precoUnitario": 150.75
    }
  ]
}
```

O campo `idCliente` possui um índice MongoDB denominado `idx_id_cliente`.

Os campos monetários usam `DECIMAL128` para evitar problemas de precisão em operações financeiras.

## Testes

Execute todos os testes:

```powershell
.\mvnw.cmd test
```

## Limitações atuais

- Sem DLQ: mensagem que falha ao persistir é registrada no log e rejeitada sem requeue (não trava a fila, mas também não é reprocessada).
- Sem autenticação nos endpoints (demonstração de portfólio com dados fictícios).

## Deploy no Railway (demo de portfólio, mesmo projeto das outras APIs)

No projeto do Railway (o mesmo da fisio), adicione os serviços **MongoDB** e **RabbitMQ** e este repositório como serviço (o `Dockerfile` da raiz é detectado). Variáveis do serviço da API:

```text
SPRING_DATA_MONGODB_URI=${{MongoDB.MONGO_URL}}
SPRING_RABBITMQ_HOST=${{RabbitMQ.RAILWAY_PRIVATE_DOMAIN}}
SPRING_RABBITMQ_PORT=5672
SPRING_RABBITMQ_USERNAME=${{RabbitMQ.RABBITMQ_DEFAULT_USER}}
SPRING_RABBITMQ_PASSWORD=${{RabbitMQ.RABBITMQ_DEFAULT_PASS}}
DEMO_SEED=true
```

(Ajuste `MongoDB`/`RabbitMQ` se os serviços tiverem outro nome no projeto. Alternativa ao host/porta: `SPRING_RABBITMQ_ADDRESSES=host:5672`.)

Gere o domínio público do serviço e abra `/swagger-ui.html`: `GET /pedidos` lista os pedidos fictícios 1001–1003 do seed; `POST /pedidos` registra um novo com o mesmo contrato do evento; publicar na fila `btg-pactual-order-created` também persiste. Com Rabbit/Mongo fora do ar a API sobe e o Swagger abre (listener reconecta em segundo plano; consulta sem Mongo responde 503 com explicação). `RABBIT_LISTENER_AUTO_STARTUP=false` sobe sem mensageria.
