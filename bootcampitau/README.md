# bootcampitau

Desafio de Projeto da DIO: **Padrões de Projeto em Java**.
Sistema de pedidos com cálculo de frete e notificação de clientes, usando **Strategy**, **Factory** e **Observer**.

## Padrões aplicados

| Padrão | Onde | Problema que resolve |
|---|---|---|
| Strategy | `frete/Frete`, `Sedex`, `Normal`, `Retirada` | Cada transportadora tem seu cálculo, sem `if/else` no pedido |
| Factory | `frete/FreteFactory` | Centraliza a criação da estratégia a partir do `TipoFrete` |
| Observer | `dominio/Pedido`, `PedidoObserver`, `notificacao/*` | Um evento do pedido dispara vários canais sem acoplamento |

## Diagrama de classes

```mermaid
classDiagram
    class Pedido {
        +criar()
        +pagar()
        +enviar()
        +frete() BigDecimal
        +adicionarObserver(PedidoObserver)
        +removerObserver(PedidoObserver)
    }
    class Frete {
        <<interface>>
        +calcular(Pedido) BigDecimal
        +prazoDias() int
    }
    class FreteFactory {
        +de(TipoFrete) Frete
    }
    class PedidoObserver {
        <<interface>>
        +atualizar(Pedido, EventoPedido)
    }
    Frete <|.. Sedex
    Frete <|.. Normal
    Frete <|.. Retirada
    PedidoObserver <|.. EmailNotificador
    PedidoObserver <|.. SmsNotificador
    PedidoObserver <|.. LogAuditoria
    Pedido --> FreteFactory
    FreteFactory --> Frete
    Pedido o--> PedidoObserver
```

## Regras de negócio

| Frete | Cálculo | Prazo |
|---|---|---|
| Sedex | R$ 20,00 + R$ 5,00/kg | 2 dias |
| Normal | R$ 10,00 + R$ 2,00/kg; grátis se subtotal > R$ 300,00 | 7 dias |
| Retirada | R$ 0,00 | 0 |

- Dinheiro com `BigDecimal`, 2 casas, `HALF_UP`.
- Peso total = soma de (peso × quantidade) dos itens.
- Um observer que lança exceção é registrado em log e não impede os demais.
- Lista de observers com `CopyOnWriteArrayList` (thread-safe).

## Como rodar

Requisitos: Java 17+ e Maven.

```bash
mvn test
mvn compile exec:java
```

Saída esperada do `Main` (trecho):

```text
SEDEX    frete R$ 27.00 | prazo 2 dia(s) | total R$ 297.00
NORMAL   frete R$ 12.80 | prazo 7 dia(s) | total R$ 282.80
RETIRADA frete R$ 0.00 | prazo 0 dia(s) | total R$ 270.00
```

## Como estender

**Nova transportadora**
1. Adicione o valor em `TipoFrete`.
2. Crie a classe implementando `Frete`.
3. Registre-a no mapa de `FreteFactory`.

**Novo canal de notificação**
1. Crie uma classe implementando `PedidoObserver`.
2. Registre com `pedido.adicionarObserver(...)`.

Nenhuma classe existente precisa ser alterada (princípio Aberto/Fechado).

## Estrutura

```text
src/main/java/br/com/celsonaemen/pedidos/
  dominio/      Item, Pedido, EventoPedido, PedidoObserver, PedidoException
  frete/        Frete, Sedex, Normal, Retirada, FreteFactory, TipoFrete
  notificacao/  EmailNotificador, SmsNotificador, LogAuditoria
  app/          Main
src/test/java/...  testes JUnit 5
```
