package pousada;

import java.time.LocalDate;

import pousada.banco.BancoDeDados;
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
 * Roteiro automático (sem digitação) que demonstra todos os padrões.
 * Rode com: executar.ps1 -Demo   (ou: java -cp out pousada.Main demo)
 *
 *  Singleton  -> pousada.banco.BancoDeDados
 *  Builder    -> pousada.modelo.Reserva.Builder
 *  Decorator  -> pousada.tarifa.*            (estrutural)
 *  Observer   -> pousada.observer.* + ReservaServico (comportamental)
 */
public class Demonstracao {

    public static void executar() {
        titulo("POUSADA BELA VISTA — Sistema de Reservas");

        HospedeRepositorio hospedes = new HospedeRepositorio();
        QuartoRepositorio quartos = new QuartoRepositorio();
        ReservaRepositorio reservas = new ReservaRepositorio();

        // ------------------------------------------------------------------
        titulo("1) SINGLETON — BancoDeDados");
        BancoDeDados b1 = BancoDeDados.getInstance();
        BancoDeDados b2 = BancoDeDados.getInstance();
        System.out.println("b1 == b2 ? " + (b1 == b2) + "  (mesma instância compartilhada pelos 3 repositórios)");

        // ------------------------------------------------------------------
        titulo("2) CRUD de Quartos");
        Quarto q101 = quartos.salvar(new Quarto(101, TipoQuarto.STANDARD, 180.0));
        Quarto q201 = quartos.salvar(new Quarto(201, TipoQuarto.LUXO, 290.0));
        Quarto q301 = quartos.salvar(new Quarto(301, TipoQuarto.CHALE, 420.0));
        Quarto q102 = quartos.salvar(new Quarto(102, TipoQuarto.STANDARD, 170.0));
        quartos.listarTodos().forEach(q -> System.out.println("  " + q));

        System.out.println("\n> Atualizando diária do quarto 201 para R$ 310,00");
        q201.setValorDiaria(310.0);
        quartos.atualizar(q201);
        System.out.println("  " + quartos.buscarPorId(q201.getId()).orElseThrow());

        System.out.println("\n> Removendo quarto 102");
        System.out.println("  removido? " + quartos.remover(q102.getId()));
        System.out.println("  total de quartos: " + quartos.listarTodos().size());

        // ------------------------------------------------------------------
        titulo("3) CRUD de Hóspedes");
        Hospede ana = hospedes.salvar(new Hospede("Ana Souza", "111.111.111-11", "ana@email.com", "(11) 90000-0001"));
        Hospede bruno = hospedes.salvar(new Hospede("Bruno Lima", "222.222.222-22", "bruno@email.com", "(11) 90000-0002"));
        Hospede carla = hospedes.salvar(new Hospede("Carla Dias", "333.333.333-33", "carla@email.com", "(11) 90000-0003"));
        hospedes.listarTodos().forEach(h -> System.out.println("  " + h));

        System.out.println("\n> Atualizando telefone do Bruno");
        bruno.setTelefone("(11) 98888-7777");
        hospedes.atualizar(bruno);
        System.out.println("  " + hospedes.buscarPorId(bruno.getId()).orElseThrow());

        System.out.println("\n> Tentando cadastrar CPF duplicado");
        tentar(() -> hospedes.salvar(new Hospede("Ana Clone", "111.111.111-11", "x@x.com", "-")));

        // ------------------------------------------------------------------
        titulo("4) OBSERVER — inscrevendo setores da pousada");
        ReservaServico servico = new ReservaServico(reservas);
        servico.inscrever(new Recepcao());
        servico.inscrever(new NotificadorEmail());
        servico.inscrever(new EquipeLimpeza());
        System.out.println("  Inscritos: Recepção, NotificadorEmail, EquipeLimpeza");

        // ------------------------------------------------------------------
        titulo("5) BUILDER + DECORATOR — criando reservas");
        LocalDate hoje = LocalDate.of(2026, 12, 1);

        Reserva r1 = servico.criar(Reserva.builder()
                .hospede(ana)
                .quarto(q201)
                .periodo(hoje, hoje.plusDays(3))
                .pessoas(2)
                .comCafeDaManha()
                .comEstacionamento()
                .observacoes("Lua de mel — deixar flores no quarto")
                .build());
        System.out.println("  " + r1);

        Reserva r2 = servico.criar(Reserva.builder()
                .hospede(bruno)
                .quarto(q301)
                .periodo(hoje.plusDays(5), hoje.plusDays(7))
                .pessoas(3)
                .comCafeDaManha()
                .comPet()
                .build());
        System.out.println("  " + r2);

        // Reserva mínima: só os campos obrigatórios
        Reserva r3 = servico.criar(Reserva.builder()
                .hospede(carla)
                .quarto(q101)
                .periodo(hoje, hoje.plusDays(1))
                .build());
        System.out.println("  " + r3);

        System.out.println("\n> Builder validando regras de negócio:");
        tentar(() -> Reserva.builder().hospede(carla).quarto(q101)
                .periodo(hoje, hoje.plusDays(2)).pessoas(5).build());
        tentar(() -> Reserva.builder().hospede(carla).quarto(q101)
                .periodo(hoje.plusDays(3), hoje).build());
        tentar(() -> Reserva.builder().quarto(q101).periodo(hoje, hoje.plusDays(1)).build());

        System.out.println("\n> Repositório impedindo conflito de datas (quarto 201 já ocupado):");
        tentar(() -> servico.criar(Reserva.builder().hospede(carla).quarto(q201)
                .periodo(hoje.plusDays(1), hoje.plusDays(2)).build()));

        // ------------------------------------------------------------------
        titulo("6) OBSERVER — ciclo de vida das reservas");
        System.out.println("> Confirmando reserva #" + r1.getId());
        servico.confirmar(r1.getId());
        System.out.println("> Check-in reserva #" + r1.getId());
        servico.fazerCheckIn(r1.getId());
        System.out.println("> Check-out reserva #" + r1.getId());
        servico.fazerCheckOut(r1.getId());

        System.out.println("\n> Confirmando e depois cancelando reserva #" + r2.getId());
        servico.confirmar(r2.getId());
        servico.cancelar(r2.getId());

        System.out.println("\n> Transição inválida (check-out sem check-in):");
        tentar(() -> servico.fazerCheckOut(r3.getId()));

        // ------------------------------------------------------------------
        titulo("7) CRUD de Reservas — estado final");
        reservas.listarTodos().forEach(r -> System.out.println("  " + r));

        System.out.println("\n> Removendo hóspede com reserva (deve falhar):");
        tentar(() -> hospedes.remover(ana.getId()));

        System.out.println("\n> Removendo reserva #" + r3.getId() + " e depois a hóspede Carla:");
        System.out.println("  reserva removida? " + reservas.remover(r3.getId()));
        System.out.println("  hóspede removida? " + hospedes.remover(carla.getId()));
        System.out.println("  hóspedes restantes: " + hospedes.listarTodos().size());

        titulo("FIM");
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=".repeat(70));
        System.out.println(" " + texto);
        System.out.println("=".repeat(70));
    }

    /** Executa uma ação esperando erro de validação e imprime a mensagem. */
    private static void tentar(Runnable acao) {
        try {
            acao.run();
            System.out.println("  (nenhum erro)");
        } catch (RuntimeException e) {
            System.out.println("  ERRO esperado: " + e.getMessage());
        }
    }
}
