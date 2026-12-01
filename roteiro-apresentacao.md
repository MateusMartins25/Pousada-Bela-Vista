# Roteiro de Apresentação — Pousada com Padrões de Projeto

Duração prevista: **8 a 10 minutos**.
Legenda: 🗣️ = o que falar · 🖥️ = o que fazer na tela · ⌨️ = o que digitar

---

## 0. Antes de começar (preparação — não aparece na apresentação)

1. Abrir o **VS Code** (ou IntelliJ) na pasta do projeto com estes arquivos já abertos em abas, nesta ordem:
   1. `src/pousada/banco/BancoDeDados.java`
   2. `src/pousada/modelo/Reserva.java`
   3. `src/pousada/tarifa/TarifaDecorator.java`
   4. `src/pousada/servico/ReservaServico.java`
   5. `src/pousada/observer/EquipeLimpeza.java`
2. Abrir o **PowerShell** e deixar pronto (fonte grande: `Ctrl` + `+`):
   ```powershell
   cd C:\Users\User\Desktop\pousada-design-patterns\pousada-design-patterns
   $env:PATH = "C:\Users\User\.jdks\jbr-21.0.11\bin;$env:PATH"
   ```
3. Rodar uma vez para testar e sair com `0`:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\executar.ps1
   ```
4. Ter este roteiro aberto em outra tela (ou impresso).

---

## 1. Abertura (≈ 30 s)

🗣️ "Meu nome é Mateus Martins. O domínio que eu escolhi foi uma **pousada**: o sistema faz o cadastro de **quartos**, **hóspedes** e **reservas**, calcula o valor da hospedagem com serviços adicionais e acompanha a reserva desde a criação até o check-out.
O projeto foi feito em **Java**, sem bibliotecas externas, e usa quatro padrões: **Singleton** e **Builder**, que são criacionais, **Decorator**, que é estrutural, e **Observer**, que é comportamental."

---

## 2. Estrutura do projeto (≈ 1 min)

🖥️ Mostrar a árvore de pastas no explorador do editor.

🗣️ "O código está dividido em camadas:
- `modelo` tem as entidades: Quarto, Hóspede e Reserva;
- `repositorio` faz o CRUD — salvar, buscar, listar, atualizar e remover;
- `banco` é onde os dados ficam guardados, em memória;
- `tarifa` é o cálculo do preço;
- `observer` e `servico` cuidam do ciclo de vida da reserva;
- e `console` é o menu interativo, onde o usuário digita as operações."

---

## 3. Os padrões no código (≈ 4 min — 1 min cada)

### 3.1 Singleton — `BancoDeDados.java`

🖥️ Mostrar o construtor `private`, a classe `Holder` e o `getInstance()`.

🗣️ "O **Singleton** garante que uma classe tenha **uma única instância**.
Aqui eu usei no banco de dados em memória, porque os três repositórios precisam enxergar **os mesmos dados**: a reserva aponta para um hóspede e um quarto, e para remover um hóspede eu preciso consultar as reservas. Se cada repositório criasse o seu próprio banco, os dados ficariam separados e os IDs iam se repetir.
O construtor é **privado**, então ninguém consegue dar `new` de fora. A instância fica dentro dessa classe interna `Holder`, que a JVM só carrega na primeira chamada do `getInstance()` — isso deixa a criação **preguiçosa** e **segura com várias threads**, sem precisar de `synchronized`."

### 3.2 Builder — `Reserva.java`

🖥️ Mostrar o construtor `private Reserva(Builder b)`, depois descer até a classe `Builder` e o método `build()`.

🗣️ "O **Builder** serve para montar um objeto complexo **passo a passo**.
Uma reserva tem 4 dados obrigatórios — hóspede, quarto, check-in e check-out — e 5 opcionais — número de pessoas, café, estacionamento, pet e observações. Sem o Builder eu teria um construtor com 9 parâmetros, tipo `new Reserva(ana, q201, d1, d2, 2, true, false, true, null)` — ninguém sabe o que é cada `true`.
Com o Builder fica `Reserva.builder().hospede(ana).quarto(q201).comCafeDaManha().build()`, que se lê como uma frase.
O construtor da Reserva é **privado**, então a única forma de criar uma reserva é pelo `build()`, que **valida as regras** — check-out depois do check-in, lotação do quarto — antes de o objeto existir. E é no `build()` também que eu monto a tarifa com os Decorators, que é o próximo padrão."

### 3.3 Decorator — `TarifaDecorator.java`

🖥️ Mostrar a linha `return tarifa.calcular(noites, pessoas) + adicional(noites, pessoas);`. Depois voltar ao `build()` da Reserva e mostrar as linhas `t = new Cafe(t)`, `t = new Estacionamento(t)`.

🗣️ "O **Decorator** acrescenta responsabilidades a um objeto **embrulhando** ele em outro com a mesma interface.
O preço é a diária mais os serviços que o hóspede escolhe: café, estacionamento e pet. Se eu usasse herança, precisaria de uma classe para cada combinação — QuartoComCafe, QuartoComCafeEEstacionamento… seriam 8 classes, e cada serviço novo dobraria esse número.
Com o Decorator, cada serviço é uma classe que **embrulha a tarifa anterior**: ela pergunta o valor para quem está dentro dela e soma o seu próprio valor. É como um sorvete onde você vai colocando coberturas.
Para criar um serviço novo, como um passeio de barco, é só criar mais uma classe, sem mexer nas que já existem."

### 3.4 Observer — `ReservaServico.java` + `EquipeLimpeza.java`

🖥️ Em `ReservaServico`, mostrar a lista `observadores`, o `inscrever()` e o `for` do `notificar()`. Depois abrir `EquipeLimpeza` e mostrar o `if (... CHECK_OUT)`.

🗣️ "O **Observer** cria uma relação de **um para muitos**: quando um objeto muda, todos os interessados são avisados automaticamente.
Quando uma reserva muda de status, vários setores precisam reagir: a **Recepção** registra tudo, o **E-mail** avisa o hóspede e a **Limpeza** limpa o quarto no check-out.
O `ReservaServico` é o **sujeito**: ele só tem uma lista de observadores e, quando o status muda, percorre a lista avisando cada um. Ele **não sabe** o que cada setor faz.
Cada observador decide o que fazer — a Limpeza, por exemplo, ignora tudo que não for check-out.
Se amanhã a pousada quiser um setor Financeiro, é só criar a classe e inscrever, sem alterar o serviço."

---

## 4. Demonstração ao vivo (≈ 4 min)

🖥️ No PowerShell:
```powershell
powershell -ExecutionPolicy Bypass -File .\executar.ps1
```

🗣️ "Logo que o programa abre, aparece a mensagem `[Singleton] BancoDeDados criado` — e ela vai aparecer **uma vez só** durante toda a execução."

### 4.1 Carregar dados de exemplo
| ⌨️ Digitar | O que aparece / o que falar |
|---|---|
| `4` | Lista 3 quartos (101, 201, 301) e 3 hóspedes (Ana, Bruno, Carla). 🗣️ "Carrego alguns dados de exemplo para não precisar digitar tudo." |

### 4.2 CRUD de quartos (Read e Update)
| ⌨️ Digitar | O que aparece / o que falar |
|---|---|
| `1` → `2` | Lista os quartos. 🗣️ "Listagem — o R do CRUD." |
| `4` → ID `1` | Mostra o quarto 101. |
| `ENTER` (número) → `ENTER` (tipo) → `200` (diária) | `Atualizado: ... diaria=R$ 200,00`. 🗣️ "Atualização — ENTER mantém o valor atual." |
| `0` | Volta ao menu principal. |

### 4.3 CRUD de hóspedes (Create + validação)
| ⌨️ Digitar | O que aparece / o que falar |
|---|---|
| `2` → `1` | Começa o cadastro. |
| `João Conceição` → `444.444.444-44` → `joao@email.com` → `(11) 90000-0004` | `Cadastrado: Hospede[id=4, ...]`. |
| `1` → `Teste` → `111.111.111-11` → `t@t.com` → `0000` | `ERRO: Já existe hóspede com CPF 111.111.111-11`. 🗣️ "O repositório não deixa cadastrar CPF repetido." |
| `0` | Volta. |

### 4.4 Nova reserva — Builder + Decorator ⭐
| ⌨️ Digitar | O que aparece / o que falar |
|---|---|
| `3` → `1` | Mostra hóspedes e quartos disponíveis. |
| hóspede `1` → quarto `2` | Ana, quarto 201 (Luxo, R$ 310). |
| `01/12/2026` → `04/12/2026` → `2` | 3 noites, 2 pessoas. |
| café `s` → estacionamento `s` → pet `n` | 🗣️ "Cada resposta é um passo do **Builder**, e cada 'sim' vira um **Decorator** na tarifa." |
| `Lua de mel` | Aparece a reserva com `tarifa: Diária R$ 310,00 + Café da manhã + Estacionamento` e **`total : R$ 1200,00`**. |

🗣️ Explicar a conta: "A diária dá 310 × 3 = 930. O Café embrulha a diária e soma 35 × 2 pessoas × 3 noites = 210. O Estacionamento embrulha o café e soma 20 × 3 = 60. Total: **1.200**."

### 4.5 Validações do Builder e do repositório
| ⌨️ Digitar | O que aparece / o que falar |
|---|---|
| `1` → hóspede `4` → quarto `1` → `10/12/2026` → `12/12/2026` → pessoas `5` → `n` `n` `n` → `ENTER` | `ERRO: Quarto Standard comporta no máximo 2 pessoa(s).` 🗣️ "Quem barrou foi o `build()` do **Builder** — a reserva inválida nem chega a existir." |
| `1` → hóspede `2` → quarto `2` → `02/12/2026` → `03/12/2026` → `1` → `n` `n` `n` → `ENTER` | `ERRO: Quarto 201 já está reservado nesse período.` 🗣️ "Aqui foi o repositório: conflito de datas com a reserva da Ana." |

### 4.6 Ciclo de vida — Observer ⭐
| ⌨️ Digitar | O que aparece / o que falar |
|---|---|
| `6` → `1` | `ERRO: Não é possível ir de PENDENTE para CHECK_OUT`. 🗣️ "O serviço não deixa pular etapas." |
| `4` → `1` (confirmar) | `[Recepção] ... PENDENTE -> CONFIRMADA` e `[E-mail -> ana@email.com] Sua reserva #1 foi confirmada!` 🗣️ "O serviço avisou **todos** os observadores; Recepção e E-mail reagiram." |
| `5` → `1` (check-in) | Só aparece `[Recepção]`. 🗣️ "Todos receberam o aviso, mas **cada um decide** o que fazer: E-mail e Limpeza ignoram o check-in." |
| `6` → `1` (check-out) | `[Recepção]`, `[E-mail] Obrigado pela estadia` e **`[Limpeza] Quarto 201 liberado`**. 🗣️ "No check-out os três reagem." |
| `2` | Lista a reserva com `status=CHECK_OUT`. |
| `0` | Volta. |

### 4.7 Delete com regra
| ⌨️ Digitar | O que aparece / o que falar |
|---|---|
| `2` → `5` → ID `1` → `s` | `ERRO: Hóspede 1 possui reservas e não pode ser removido.` 🗣️ "O D do CRUD também tem regra: não dá para remover hóspede com reserva." |
| `0` → `0` | `Até logo!` |

---

## 5. Encerramento (≈ 30 s)

🗣️ "Recapitulando:
- **Singleton** garante um único banco de dados compartilhado;
- **Builder** monta a reserva passo a passo e valida as regras;
- **Decorator** compõe o preço com os serviços adicionais;
- **Observer** avisa os setores da pousada quando a reserva muda.
O que o Decorator e o Observer têm em comum é o **princípio aberto/fechado**: dá para adicionar um serviço ou um setor novo **sem modificar** o código que já funciona. Obrigado!"

---

## 6. Perguntas que o professor pode fazer

**"Por que o Singleton e não uma variável estática comum?"**
Porque o Singleton controla a criação (construtor privado) e só cria quando alguém precisa (lazy). Uma variável estática pública poderia ser trocada por qualquer um.

**"Seu Singleton é thread-safe?"**
Sim. A JVM garante que a classe `Holder` é carregada uma única vez, de forma segura, na primeira chamada do `getInstance()`. Não precisa de `synchronized`.

**"Qual a desvantagem do Singleton?"**
É um estado global: deixa o código mais acoplado e dificulta testes, porque não dá para trocar o banco por um falso facilmente.

**"Por que o Builder é uma classe interna (static nested)?"**
Para poder acessar o construtor privado da `Reserva`. Assim, a única forma de criar uma reserva é pelo Builder.

**"Qual a diferença entre Decorator e herança?"**
Herança é fixa, decidida quando o código é escrito. O Decorator combina comportamentos **em tempo de execução**, conforme o que o usuário escolhe, e evita a explosão de subclasses.

**"Faz diferença a ordem dos decorators?"**
Para o valor total, não, porque cada um só soma. Muda apenas a ordem do texto na descrição da tarifa.

**"Qual a diferença entre Decorator e Observer?"**
O Decorator **acrescenta comportamento** a um objeto (estrutural). O Observer **comunica uma mudança** a vários objetos (comportamental).

**"O que é o sujeito e o que é o observador no seu código?"**
Sujeito: `ReservaServico`. Observadores: `Recepcao`, `NotificadorEmail` e `EquipeLimpeza`, que implementam a interface `ReservaObserver`.

**"Como adicionaria um setor Financeiro?"**
Criaria `class Financeiro implements ReservaObserver`, com a lógica no `onStatusAlterado`, e chamaria `servico.inscrever(new Financeiro())`. O `ReservaServico` não muda.

**"Onde estão os dados? E se fechar o programa?"**
Em memória, dentro do `BancoDeDados`. Ao fechar, os dados se perdem. Para persistir, bastaria trocar a implementação dos repositórios (por JDBC, por exemplo) sem mexer no resto.

---

## 7. Plano B (se algo der errado)

| Problema | Solução |
|---|---|
| `não é reconhecido ... executar.ps1` | Faltou o `cd` para a pasta do projeto. |
| `execução de scripts foi desabilitada` | Usar `powershell -ExecutionPolicy Bypass -File .\executar.ps1`. |
| `javac não é reconhecido` | Faltou o comando do `$env:PATH` nessa janela. |
| Digitou algo errado no menu | O programa pergunta de novo ou mostra `ERRO` e volta ao menu — é só continuar. |
| O menu travou ou ficou confuso | Sair com `0` e rodar a demonstração automática: `powershell -ExecutionPolicy Bypass -File .\executar.ps1 -Demo`. |
