# bootcampitau
Sistema de Gestão de Pedidos — Java

Implementação de um sistema de gestão de pedidos desenvolvido em Java 17, aplicando padrões de projeto para organizar regras de negócio, cálculo de frete e comunicação entre componentes.

O projeto foi desenvolvido como desafio prático de Programação Orientada a Objetos e Padrões de Projeto, com foco em separação de responsabilidades, baixo acoplamento, extensibilidade e testes automatizados.

Visão geral

O sistema permite criar pedidos, calcular valores de frete conforme a modalidade escolhida e notificar diferentes componentes quando ocorrem mudanças no ciclo de vida do pedido.

A implementação utiliza três padrões de projeto:

* Strategy: encapsula diferentes políticas de cálculo de frete.
* Factory: centraliza a seleção e instanciação das estratégias.
* Observer: permite que múltiplos observadores recebam eventos do pedido sem acoplamento direto.

Tecnologias

Tecnologia	Aplicação
Java 17	Linguagem principal
Maven	Gerenciamento de dependências e build
JUnit 5	Testes automatizados
BigDecimal	Precisão em operações monetárias
Java Records	Modelagem de dados imutáveis
EnumMap	Registro das estratégias de frete
CopyOnWriteArrayList	Gerenciamento concorrente de observers

Arquitetura e organização

O projeto está organizado por responsabilidade dentro do pacote br.com.celsonaemen.pedidos.

bootcampitau/
├── pom.xml
├── README.md
├── .gitignore
├── src/
│   ├── main/
│   │   └── java/
│   │       └── br/com/celsonaemen/pedidos/
│   │           ├── app/
│   │           │   └── Main.java
│   │           ├── dominio/
│   │           │   ├── EventoPedido.java
│   │           │   ├── Item.java
│   │           │   ├── Pedido.java
│   │           │   ├── PedidoException.java
│   │           │   └── PedidoObserver.java
│   │           ├── frete/
│   │           │   ├── Frete.java
│   │           │   ├── FreteFactory.java
│   │           │   ├── Normal.java
│   │           │   ├── Retirada.java
│   │           │   ├── Sedex.java
│   │           │   └── TipoFrete.java
│   │           └── notificacao/
│   │               ├── EmailNotificador.java
│   │               ├── LogAuditoria.java
│   │               └── SmsNotificador.java
│   └── test/
│       └── java/
│           └── br/com/celsonaemen/pedidos/
│               ├── frete/
│               │   ├── FreteFactoryTest.java
│               │   └── FreteTest.java
│               └── notificacao/
│                   └── PedidoObserverTest.java

Padrões de projeto aplicados

1. Strategy — Cálculo de frete

O padrão Strategy permite encapsular cada modalidade de frete em uma implementação independente da interface Frete.

Implementações:

* Sedex
* Normal
* Retirada

Cada estratégia define seu próprio cálculo e prazo de entrega. Dessa forma, a classe Pedido utiliza a abstração Frete, sem precisar conhecer os detalhes de cada modalidade.

2. Factory — Seleção de estratégia

A classe FreteFactory centraliza a obtenção da estratégia correspondente ao tipo de frete.

O registro utiliza EnumMap, associando cada valor de TipoFrete à sua implementação.

Isso evita espalhar condicionais de seleção pela aplicação e concentra a responsabilidade de criação em um único componente.

3. Observer — Notificações de eventos

O padrão Observer permite que o pedido publique eventos para diferentes observadores.

Eventos disponíveis:

* CRIADO
* PAGO
* ENVIADO

Observadores implementados:

* EmailNotificador
* SmsNotificador
* LogAuditoria

Os observadores podem ser registrados e removidos dinamicamente. A falha de um observador é isolada para não interromper a notificação dos demais.

Diagrama de classes

classDiagram
    class Pedido {
        +criar()
        +pagar()
        +enviar()
        +frete() BigDecimal
        +total() BigDecimal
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

Regras de negócio

Modalidades de frete

Modalidade	Regra de cálculo	Prazo
Sedex	R$ 20,00 + R$ 5,00 por kg	2 dias
Normal	R$ 10,00 + R$ 2,00 por kg	7 dias
Retirada	Sem custo	0 dias

Frete grátis: pedidos com subtotal superior a R$ 300,00 recebem frete normal gratuito. A modalidade Sedex não participa dessa regra.

Cálculo de peso

O peso total considera o peso unitário multiplicado pela quantidade de cada item:

Peso total = Σ (peso unitário × quantidade)

Precisão monetária

Os cálculos financeiros utilizam BigDecimal, com escala de duas casas decimais e arredondamento HALF_UP, evitando imprecisões associadas ao uso de double.

Ciclo de vida do pedido

O fluxo de eventos respeita a seguinte sequência:

CRIADO → PAGO → ENVIADO

Transições inválidas são rejeitadas por meio de exceções de domínio.

Testes automatizados

A suíte de testes utiliza JUnit 5 para validar os principais comportamentos.

Classe de teste	Cobertura funcional
FreteTest	Cálculos, peso, frete grátis, limites e prazos
FreteFactoryTest	Seleção das estratégias
PedidoObserverTest	Notificações, remoção, falhas isoladas e ciclo de vida

Como executar

Pré-requisitos

* JDK 17 ou superior
* Maven 3.8 ou superior
* Git

Clonar o repositório

git clone https://github.com/celsonaemen/bootcampitau.git
cd bootcampitau/bootcampitau

Executar os testes

mvn clean test

Compilar o projeto

mvn clean package

Executar a aplicação

mvn exec:java

Princípios de engenharia aplicados

O projeto utiliza conceitos de engenharia de software e orientação a objetos:

* Encapsulamento: regras de negócio mantidas nas classes responsáveis.
* Abstração: interfaces para estratégias e observadores.
* Polimorfismo: implementações intercambiáveis de Frete.
* SRP: separação entre domínio, frete, notificações e aplicação.
* OCP: extensão das modalidades e observadores por meio de novas implementações.
* DIP: dependência de abstrações em vez de implementações concretas nos pontos de integração.

Possíveis evoluções

* Persistência de pedidos em banco de dados.
* API REST para criação e consulta de pedidos.
* Integração com serviços reais de e-mail e SMS.
* Histórico persistente de eventos.
* Testes de integração e cobertura automatizada.
* Integração contínua com GitHub Actions.

Objetivo do projeto

Demonstrar a aplicação prática de padrões de projeto em Java, com foco em código organizado, responsabilidades bem definidas, extensibilidade e validação por testes automatizados.

⸻

Desenvolvido por Gutocodes

Repositório: github.com/celsonaemen/bootcampitau
