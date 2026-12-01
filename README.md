# Pousada Bela Vista — Sistema de Reservas com Padrões de Projeto

**Aluno:** Mateus Martins
**Matrícula:** 202210506139

Avaliação Prática — Padrões de Projeto (apresentação em 01/12/2026).

## Domínio

Sistema de gestão de uma pousada com **CRUD** de quartos, hóspedes e reservas, cálculo de tarifa com serviços adicionais (café da manhã, estacionamento, pet) e acompanhamento do ciclo de vida da reserva:

```
PENDENTE ─► CONFIRMADA ─► CHECK_IN ─► CHECK_OUT
    │            │
    └────────────┴─► CANCELADA
```

## Padrões de projeto utilizados

| Padrão | Categoria | Classe(s) |
|---|---|---|
| **Singleton** | Criacional | [`BancoDeDados`](src/pousada/banco/BancoDeDados.java) |
| **Builder** | Criacional | [`Reserva.Builder`](src/pousada/modelo/Reserva.java) |
| **Decorator** | Estrutural | [`pousada.tarifa`](src/pousada/tarifa) |
| **Observer** | Comportamental | [`pousada.observer`](src/pousada/observer) + [`ReservaServico`](src/pousada/servico/ReservaServico.java) |

A explicação de cada padrão (aplicabilidade e justificativa) está em [`doc/padroes-de-projeto.md`](doc/padroes-de-projeto.md).

## Estrutura

```
src/pousada/
├── Main.java                 # ponto de entrada (menu ou demonstração)
├── Demonstracao.java         # roteiro automático que demonstra todos os padrões
├── console/                  # menu interativo (MenuPousada) e leitura de dados (Entrada)
├── banco/BancoDeDados.java   # Singleton (banco em memória)
├── modelo/                   # Hospede, Quarto, Reserva (+Builder), enums
├── tarifa/                   # Decorator: Tarifa, TarifaDiaria, Cafe, Estacionamento, PetFriendly
├── repositorio/              # CRUD: Repositorio<T> + implementações
├── observer/                 # Observer: Recepcao, NotificadorEmail, EquipeLimpeza
└── servico/ReservaServico.java   # Sujeito do Observer / regras de status
```

## Como executar

Requisito: **JDK 17 ou superior**.

Windows (PowerShell):
```powershell
.\executar.ps1          # menu interativo
.\executar.ps1 -Demo    # demonstração automática
```

Linux / macOS / Git Bash:
```sh
./executar.sh           # menu interativo
./executar.sh demo      # demonstração automática
```

Ou manualmente:
```sh
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out pousada.Main          # menu interativo
java -cp out pousada.Main demo     # demonstração automática
```

### Menu interativo
O usuário escolhe a operação pelo número e digita os dados:

```
MENU PRINCIPAL
  1 - Quartos      (cadastrar, listar, buscar, atualizar, remover)
  2 - Hóspedes     (cadastrar, listar, buscar, atualizar, remover)
  3 - Reservas     (nova, listar, buscar, confirmar, check-in, check-out, cancelar, remover)
  4 - Carregar dados de exemplo
  0 - Sair
```

- **Nova reserva** usa o `Reserva.Builder`: cada resposta vira um passo do builder, e cada adicional escolhido (café, estacionamento, pet) vira um Decorator na tarifa.
- **Confirmar / check-in / check-out / cancelar** passam pelo `ReservaServico`, e os observadores (Recepção, E-mail, Limpeza) reagem na hora.
- Erros de regra de negócio (CPF duplicado, datas inválidas, quarto já reservado, transição de status proibida) aparecem como mensagem e o programa volta ao menu.

### Demonstração automática
Executa, sem digitação, um roteiro que demonstra em ordem: o Singleton, o CRUD de quartos e hóspedes, a criação de reservas com o Builder (incluindo validações), o cálculo da tarifa com Decorators e as notificações do Observer ao longo do ciclo de vida das reservas.
