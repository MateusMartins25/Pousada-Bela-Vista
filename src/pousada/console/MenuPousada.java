package pousada.console;

import java.io.Console;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import pousada.modelo.Hospede;
import pousada.modelo.Quarto;
import pousada.modelo.Reserva;
import pousada.modelo.TipoQuarto;
import pousada.observer.EquipeLimpeza;
import pousada.observer.NotificadorEmail;
import pousada.observer.Recepcao;
import pousada.repositorio.HospedeRepositorio;
import pousada.repositorio.QuartoRepositorio;
import pousada.repositorio.ReservaRepositorio;
import pousada.servico.ReservaServico;

/**
 * Menu interativo no console: o usuário escolhe a operação e digita os dados.
 *
 * Os padrões de projeto continuam sendo usados por baixo:
 *  - os repositórios compartilham o BancoDeDados (SINGLETON);
 *  - "Nova reserva" monta a Reserva com o Reserva.Builder (BUILDER), que
 *    também monta a tarifa com os adicionais (DECORATOR);
 *  - confirmar / check-in / check-out / cancelar passam pelo ReservaServico,
 *    que avisa Recepção, E-mail e Limpeza (OBSERVER).
 */
public class MenuPousada {

    private final HospedeRepositorio hospedes = new HospedeRepositorio();
    private final QuartoRepositorio quartos = new QuartoRepositorio();
    private final ReservaRepositorio reservas = new ReservaRepositorio();
    private final ReservaServico servico = new ReservaServico(reservas);
    private final Entrada entrada = new Entrada(System.in, charsetDoConsole());

    public MenuPousada() {
        // OBSERVER: inscreve os setores que reagem às mudanças de status
        servico.inscrever(new Recepcao());
        servico.inscrever(new NotificadorEmail());
        servico.inscrever(new EquipeLimpeza());
    }

    public void iniciar() {
        titulo("POUSADA BELA VISTA — Sistema de Reservas");
        try {
            while (true) {
                System.out.println();
                System.out.println("MENU PRINCIPAL");
                System.out.println("  1 - Quartos");
                System.out.println("  2 - Hóspedes");
                System.out.println("  3 - Reservas");
                System.out.println("  4 - Carregar dados de exemplo");
                System.out.println("  0 - Sair");
                int opcao = entrada.inteiro("Escolha", 0, 4);
                switch (opcao) {
                    case 1: menuQuartos(); break;
                    case 2: menuHospedes(); break;
                    case 3: menuReservas(); break;
                    case 4: executar(this::carregarExemplos); break;
                    case 0:
                        System.out.println("Até logo!");
                        return;
                }
            }
        } catch (Entrada.FimDaEntrada e) {
            System.out.println();
            System.out.println("Entrada encerrada. Até logo!");
        }
    }

    // =====================================================================
    //  QUARTOS
    // =====================================================================
    private void menuQuartos() {
        while (true) {
            titulo("QUARTOS");
            System.out.println("  1 - Cadastrar quarto");
            System.out.println("  2 - Listar quartos");
            System.out.println("  3 - Buscar quarto por ID");
            System.out.println("  4 - Atualizar quarto");
            System.out.println("  5 - Remover quarto");
            System.out.println("  0 - Voltar");
            int opcao = entrada.inteiro("Escolha", 0, 5);
            switch (opcao) {
                case 1: executar(this::cadastrarQuarto); break;
                case 2: listar(quartos.listarTodos(), "Nenhum quarto cadastrado."); break;
                case 3: executar(() -> System.out.println("  " + buscarQuarto(entrada.id("ID do quarto")))); break;
                case 4: executar(this::atualizarQuarto); break;
                case 5: executar(this::removerQuarto); break;
                case 0: return;
            }
        }
    }

    private void cadastrarQuarto() {
        int numero = entrada.inteiro("Número do quarto", 1, 9999);
        TipoQuarto tipo = escolherTipo(null);
        double diaria = entrada.valor("Valor da diária (R$)");
        Quarto q = quartos.salvar(new Quarto(numero, tipo, diaria));
        System.out.println("  Cadastrado: " + q);
    }

    private void atualizarQuarto() {
        Quarto q = buscarQuarto(entrada.id("ID do quarto"));
        System.out.println("  " + q);
        System.out.println("  (ENTER mantém o valor atual)");
        int numero = entrada.inteiroOpcional("Número", q.getNumero(), 1, 9999);
        boolean numeroEmUso = quartos.listarTodos().stream()
                .anyMatch(o -> o.getNumero() == numero && !o.getId().equals(q.getId()));
        if (numeroEmUso) throw new IllegalArgumentException("Já existe o quarto nº " + numero);
        TipoQuarto tipo = escolherTipo(q.getTipo());
        double diaria = entrada.valorOpcional("Valor da diária (R$)", q.getValorDiaria());

        q.setNumero(numero);
        q.setTipo(tipo);
        q.setValorDiaria(diaria);
        quartos.atualizar(q);
        System.out.println("  Atualizado: " + q);
    }

    private void removerQuarto() {
        Quarto q = buscarQuarto(entrada.id("ID do quarto"));
        if (entrada.simNao("Remover " + q + "?")) {
            quartos.remover(q.getId());
            System.out.println("  Quarto removido.");
        }
    }

    /** Mostra os tipos de quarto e devolve o escolhido. Com 'atual', ENTER mantém. */
    private TipoQuarto escolherTipo(TipoQuarto atual) {
        TipoQuarto[] tipos = TipoQuarto.values();
        System.out.println("  Tipos:");
        for (int i = 0; i < tipos.length; i++) {
            System.out.printf("    %d - %s (até %d pessoas)%n",
                    i + 1, tipos[i].getDescricao(), tipos[i].getCapacidadeMaxima());
        }
        if (atual == null) {
            return tipos[entrada.inteiro("Tipo", 1, tipos.length) - 1];
        }
        int indice = entrada.inteiroOpcional("Tipo", atual.ordinal() + 1, 1, tipos.length);
        return tipos[indice - 1];
    }

    // =====================================================================
    //  HÓSPEDES
    // =====================================================================
    private void menuHospedes() {
        while (true) {
            titulo("HÓSPEDES");
            System.out.println("  1 - Cadastrar hóspede");
            System.out.println("  2 - Listar hóspedes");
            System.out.println("  3 - Buscar hóspede por ID");
            System.out.println("  4 - Atualizar hóspede");
            System.out.println("  5 - Remover hóspede");
            System.out.println("  0 - Voltar");
            int opcao = entrada.inteiro("Escolha", 0, 5);
            switch (opcao) {
                case 1: executar(this::cadastrarHospede); break;
                case 2: listar(hospedes.listarTodos(), "Nenhum hóspede cadastrado."); break;
                case 3: executar(() -> System.out.println("  " + buscarHospede(entrada.id("ID do hóspede")))); break;
                case 4: executar(this::atualizarHospede); break;
                case 5: executar(this::removerHospede); break;
                case 0: return;
            }
        }
    }

    private void cadastrarHospede() {
        String nome = entrada.texto("Nome");
        String cpf = entrada.texto("CPF");
        String email = entrada.texto("E-mail");
        String telefone = entrada.texto("Telefone");
        Hospede h = hospedes.salvar(new Hospede(nome, cpf, email, telefone));
        System.out.println("  Cadastrado: " + h);
    }

    private void atualizarHospede() {
        Hospede h = buscarHospede(entrada.id("ID do hóspede"));
        System.out.println("  " + h);
        System.out.println("  (ENTER mantém o valor atual)");
        String nome = entrada.textoOpcional("Nome", h.getNome());
        String cpf = entrada.textoOpcional("CPF", h.getCpf());
        boolean cpfEmUso = hospedes.listarTodos().stream()
                .anyMatch(o -> o.getCpf().equals(cpf) && !o.getId().equals(h.getId()));
        if (cpfEmUso) throw new IllegalArgumentException("Já existe hóspede com CPF " + cpf);
        String email = entrada.textoOpcional("E-mail", h.getEmail());
        String telefone = entrada.textoOpcional("Telefone", h.getTelefone());

        h.setNome(nome);
        h.setCpf(cpf);
        h.setEmail(email);
        h.setTelefone(telefone);
        hospedes.atualizar(h);
        System.out.println("  Atualizado: " + h);
    }

    private void removerHospede() {
        Hospede h = buscarHospede(entrada.id("ID do hóspede"));
        if (entrada.simNao("Remover " + h.getNome() + "?")) {
            hospedes.remover(h.getId());
            System.out.println("  Hóspede removido.");
        }
    }

    // =====================================================================
    //  RESERVAS
    // =====================================================================
    private void menuReservas() {
        while (true) {
            titulo("RESERVAS");
            System.out.println("  1 - Nova reserva");
            System.out.println("  2 - Listar reservas");
            System.out.println("  3 - Buscar reserva por ID");
            System.out.println("  4 - Confirmar reserva");
            System.out.println("  5 - Fazer check-in");
            System.out.println("  6 - Fazer check-out");
            System.out.println("  7 - Cancelar reserva");
            System.out.println("  8 - Remover reserva");
            System.out.println("  0 - Voltar");
            int opcao = entrada.inteiro("Escolha", 0, 8);
            switch (opcao) {
                case 1: executar(this::novaReserva); break;
                case 2: listar(reservas.listarTodos(), "Nenhuma reserva cadastrada."); break;
                case 3: executar(() -> System.out.println("  " + buscarReserva(entrada.id("ID da reserva")))); break;
                case 4: executar(() -> servico.confirmar(idReservaExistente())); break;
                case 5: executar(() -> servico.fazerCheckIn(idReservaExistente())); break;
                case 6: executar(() -> servico.fazerCheckOut(idReservaExistente())); break;
                case 7: executar(() -> servico.cancelar(idReservaExistente())); break;
                case 8: executar(this::removerReserva); break;
                case 0: return;
            }
        }
    }

    /** BUILDER: cada resposta do usuário vira um passo do Reserva.Builder. */
    private void novaReserva() {
        if (hospedes.listarTodos().isEmpty() || quartos.listarTodos().isEmpty()) {
            throw new IllegalStateException(
                    "Cadastre ao menos um hóspede e um quarto antes (ou use a opção 4 do menu principal).");
        }
        System.out.println("  Hóspedes:");
        hospedes.listarTodos().forEach(h -> System.out.println("    " + h));
        Hospede hospede = buscarHospede(entrada.id("ID do hóspede"));

        System.out.println("  Quartos:");
        quartos.listarTodos().forEach(q -> System.out.println("    " + q));
        Quarto quarto = buscarQuarto(entrada.id("ID do quarto"));

        LocalDate checkIn = entrada.data("Check-in");
        LocalDate checkOut = entrada.data("Check-out");
        int pessoas = entrada.inteiro("Número de pessoas", 1, 99);

        Reserva.Builder builder = Reserva.builder()
                .hospede(hospede)
                .quarto(quarto)
                .periodo(checkIn, checkOut)
                .pessoas(pessoas);

        // Adicionais: cada "sim" vira um DECORATOR na tarifa
        if (entrada.simNao("Café da manhã (R$ 35/pessoa/noite)?")) builder.comCafeDaManha();
        if (entrada.simNao("Estacionamento (R$ 20/noite)?")) builder.comEstacionamento();
        if (entrada.simNao("Pet (taxa única de R$ 80)?")) builder.comPet();

        String obs = entrada.linha("Observações (ENTER para nenhuma): ");
        if (!obs.isEmpty()) builder.observacoes(obs);

        // build() valida as regras; o repositório verifica conflito de datas
        Reserva r = servico.criar(builder.build());
        System.out.println("  Reserva criada:");
        System.out.println("  " + r);
    }

    private void removerReserva() {
        Reserva r = buscarReserva(entrada.id("ID da reserva"));
        if (entrada.simNao("Remover a reserva #" + r.getId() + " de " + r.getHospede().getNome() + "?")) {
            reservas.remover(r.getId());
            System.out.println("  Reserva removida.");
        }
    }

    private long idReservaExistente() {
        return buscarReserva(entrada.id("ID da reserva")).getId();
    }

    // =====================================================================
    //  DADOS DE EXEMPLO
    // =====================================================================
    private void carregarExemplos() {
        if (!quartos.listarTodos().isEmpty() || !hospedes.listarTodos().isEmpty()) {
            throw new IllegalStateException("Já existem dados cadastrados; exemplos não carregados.");
        }
        quartos.salvar(new Quarto(101, TipoQuarto.STANDARD, 180.0));
        quartos.salvar(new Quarto(201, TipoQuarto.LUXO, 310.0));
        quartos.salvar(new Quarto(301, TipoQuarto.CHALE, 420.0));
        hospedes.salvar(new Hospede("Ana Souza", "111.111.111-11", "ana@email.com", "(11) 90000-0001"));
        hospedes.salvar(new Hospede("Bruno Lima", "222.222.222-22", "bruno@email.com", "(11) 90000-0002"));
        hospedes.salvar(new Hospede("Carla Dias", "333.333.333-33", "carla@email.com", "(11) 90000-0003"));
        System.out.println("  Carregados 3 quartos e 3 hóspedes:");
        quartos.listarTodos().forEach(q -> System.out.println("    " + q));
        hospedes.listarTodos().forEach(h -> System.out.println("    " + h));
    }

    // =====================================================================
    //  AUXILIARES
    // =====================================================================
    private Quarto buscarQuarto(long id) {
        return quartos.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Quarto não encontrado: " + id));
    }

    private Hospede buscarHospede(long id) {
        return hospedes.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Hóspede não encontrado: " + id));
    }

    private Reserva buscarReserva(long id) {
        return reservas.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Reserva não encontrada: " + id));
    }

    private void listar(List<?> itens, String mensagemVazia) {
        if (itens.isEmpty()) {
            System.out.println("  " + mensagemVazia);
        } else {
            itens.forEach(i -> System.out.println("  " + i));
        }
    }

    /**
     * Executa uma operação e, se uma regra de negócio for violada
     * (CPF duplicado, datas inválidas, transição de status proibida...),
     * mostra a mensagem de erro e volta ao menu em vez de encerrar o programa.
     */
    private void executar(Runnable operacao) {
        try {
            operacao.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("  ERRO: " + e.getMessage());
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=".repeat(60));
        System.out.println(" " + texto);
        System.out.println("=".repeat(60));
    }

    /** Usa a codificação do terminal para ler acentos corretamente. */
    private static Charset charsetDoConsole() {
        Console console = System.console();
        return console != null ? console.charset() : StandardCharsets.UTF_8;
    }
}
