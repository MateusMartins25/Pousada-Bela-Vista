package pousada.repositorio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pousada.banco.BancoDeDados;
import pousada.modelo.Reserva;
import pousada.modelo.StatusReserva;

public class ReservaRepositorio implements Repositorio<Reserva> {

    private final BancoDeDados banco = BancoDeDados.getInstance();
    private final Map<Long, Reserva> tabela = banco.getReservas();

    @Override
    public Reserva salvar(Reserva r) {
        if (haConflito(r))
            throw new IllegalStateException("Quarto " + r.getQuarto().getNumero()
                    + " já está reservado nesse período.");
        r.setId(banco.proximoIdReserva());
        tabela.put(r.getId(), r);
        return r;
    }

    @Override
    public Optional<Reserva> buscarPorId(Long id) {
        return Optional.ofNullable(tabela.get(id));
    }

    @Override
    public List<Reserva> listarTodos() {
        return new ArrayList<>(tabela.values());
    }

    @Override
    public Reserva atualizar(Reserva r) {
        if (r.getId() == null || !tabela.containsKey(r.getId()))
            throw new IllegalArgumentException("Reserva não encontrada: " + r.getId());
        tabela.put(r.getId(), r);
        return r;
    }

    @Override
    public boolean remover(Long id) {
        return tabela.remove(id) != null;
    }

    /** Verifica sobreposição de datas no mesmo quarto (ignorando canceladas). */
    private boolean haConflito(Reserva nova) {
        return tabela.values().stream()
                .filter(r -> r.getStatus() != StatusReserva.CANCELADA)
                .filter(r -> r.getQuarto().getId().equals(nova.getQuarto().getId()))
                .anyMatch(r -> nova.getCheckIn().isBefore(r.getCheckOut())
                        && r.getCheckIn().isBefore(nova.getCheckOut()));
    }
}
