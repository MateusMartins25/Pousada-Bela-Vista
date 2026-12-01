# Padrões de Projeto — Sistema de Reservas de Pousada

**Domínio:** gestão de uma pousada — cadastro (CRUD) de **quartos**, **hóspedes** e **reservas**, cálculo de tarifa com serviços adicionais e acompanhamento do ciclo de vida da reserva (pendente → confirmada → check-in → check-out / cancelada).
**Tecnologia:** Java 17+ (sem dependências externas).

| Padrão | Categoria | Onde está no código |
|---|---|---|
| Singleton | Criacional | `pousada.banco.BancoDeDados` |
| Builder | Criacional | `pousada.modelo.Reserva.Builder` |
| Decorator | Estrutural | `pousada.tarifa.*` (`Tarifa`, `TarifaDiaria`, `TarifaDecorator`, `Cafe`, `Estacionamento`, `PetFriendly`) |
| Observer | Comportamental | `pousada.observer.*` + `pousada.servico.ReservaServico` |

```mermaid
classDiagram
    direction LR
    class BancoDeDados {
        <<Singleton>>
        -BancoDeDados()
        +getInstance()$ BancoDeDados
    }
    class Reserva {
        -Reserva(Builder)
        +builder()$ Builder
    }
    class Builder {
        +hospede() Builder
        +quarto() Builder
        +periodo() Builder
        +pessoas() Builder
        +comCafeDaManha() Builder
        +comEstacionamento() Builder
        +comPet() Builder
        +build() Reserva
    }
    class Tarifa {
        <<interface>>
        +calcular() double
        +descricao() String
    }
    class TarifaDecorator {
        <<abstract>>
        #tarifa: Tarifa
    }
    class ReservaObserver {
        <<interface>>
        +onStatusAlterado()
    }
    class ReservaServico {
        -observadores: List
        +inscrever()
        -notificar()
    }

    Builder ..> Reserva : build()
    Builder ..> Tarifa : monta decorators
    Reserva --> Tarifa
    Tarifa <|.. TarifaDiaria
    Tarifa <|.. TarifaDecorator
    TarifaDecorator <|-- Cafe
    TarifaDecorator <|-- Estacionamento
    TarifaDecorator <|-- PetFriendly
    ReservaServico o-- ReservaObserver
    ReservaObserver <|.. Recepcao
    ReservaObserver <|.. NotificadorEmail
    ReservaObserver <|.. EquipeLimpeza
    HospedeRepositorio ..> BancoDeDados
    QuartoRepositorio ..> BancoDeDados
    ReservaRepositorio ..> BancoDeDados
    ReservaServico --> ReservaRepositorio
```

## 1. Singleton (criacional)

**Aplicabilidade:** garantir que uma classe tenha **uma única instância** e oferecer um ponto global de acesso a ela. Usado em recursos compartilhados: conexão/pool de banco, configuração, cache, log.

**Justificativa no projeto:** o `BancoDeDados` em memória guarda as tabelas de hóspedes, quartos e reservas e os geradores de ID. Os três repositórios precisam enxergar **os mesmos dados** — a reserva referencia hóspedes e quartos, e a remoção de um hóspede consulta as reservas. Se cada repositório criasse o próprio banco, os dados ficariam isolados e os IDs se repetiriam. Foi usada a variante *Initialization-on-demand holder*: construtor privado e uma classe interna estática que a JVM só carrega no primeiro `getInstance()` — inicialização preguiçosa e thread-safe sem `synchronized`. Na execução, a mensagem de criação aparece uma única vez e `b1 == b2` retorna `true`.

## 2. Builder (criacional)

**Aplicabilidade:** separar a construção de um objeto complexo da sua representação, montando-o passo a passo. Indicado quando o objeto tem muitos parâmetros, vários deles opcionais, e precisa ser validado antes de existir.

**Justificativa no projeto:** uma `Reserva` tem 4 dados obrigatórios (hóspede, quarto, check-in, check-out) e vários opcionais (nº de pessoas, café da manhã, estacionamento, pet, observações). Sem o Builder seria necessário um construtor com 9 parâmetros ou vários construtores sobrecarregados (*telescoping constructor*), difíceis de ler (`new Reserva(h, q, d1, d2, 2, true, false, true, null)`). Com a interface fluente a criação fica autoexplicativa:

```java
Reserva.builder().hospede(ana).quarto(q201).periodo(ini, fim)
       .pessoas(2).comCafeDaManha().comEstacionamento().build();
```

O construtor de `Reserva` é privado, então **toda** reserva passa por `build()`, que valida as regras de negócio (hóspede e quarto obrigatórios, check-out depois do check-in, capacidade máxima do tipo de quarto) e só então entrega um objeto consistente, com os dados da reserva imutáveis (campos `final`; apenas o `id`, gerado ao salvar, e o `status`, que muda no ciclo de vida, são alteráveis). O `build()` também é o lugar natural para montar a cadeia de Decorators da tarifa.

## 3. Decorator (estrutural)

**Aplicabilidade:** acrescentar responsabilidades a um objeto **dinamicamente**, embrulhando-o em outro objeto com a mesma interface — alternativa flexível à herança quando as combinações de funcionalidades são muitas.

**Justificativa no projeto:** o valor da hospedagem é a diária do quarto mais serviços que o hóspede combina livremente: café da manhã (R$ 35/pessoa/noite), estacionamento (R$ 20/noite) e pet (taxa única de R$ 80). Com herança seriam necessárias subclasses para cada combinação (2³ = 8, e dobraria a cada novo serviço). Com o Decorator, `TarifaDiaria` é o componente base e cada adicional estende `TarifaDecorator`, delega o cálculo à tarifa embrulhada e soma o próprio valor. Ex.: `new Estacionamento(new Cafe(new TarifaDiaria(310)))` → 3 noites, 2 pessoas = 930 + 210 + 60 = **R$ 1.200,00**. Um novo serviço (ex.: passeio de barco) é só mais uma classe, sem alterar as existentes (princípio aberto/fechado).

## 4. Observer (comportamental)

**Aplicabilidade:** definir uma dependência um-para-muitos, de modo que quando um objeto (sujeito) muda de estado, todos os seus dependentes (observadores) são notificados automaticamente, sem acoplamento entre eles.

**Justificativa no projeto:** quando uma reserva muda de status, vários setores da pousada precisam reagir de formas diferentes: a **Recepção** registra toda mudança em log, o **NotificadorEmail** avisa o hóspede na confirmação, cancelamento e check-out, e a **EquipeLimpeza** é acionada no check-out para higienizar o quarto. O `ReservaServico` (sujeito) controla as transições válidas de status e apenas chama `notificar()`; ele não conhece os detalhes de cada setor. Para incluir um novo setor (ex.: financeiro emitindo nota fiscal no check-out) basta criar um `ReservaObserver` e inscrevê-lo, sem modificar o serviço.
