package pousada.servico;

import java.util.ArrayList;
import java.util.List;

import pousada.modelo.Reserva;
import pousada.modelo.StatusReserva;
import pousada.observer.ReservaObserver;
import pousada.repositorio.ReservaRepositorio;

/**
 * Regras do ciclo de vida da reserva.
 *
 * PADRÃO COMPORTAMENTAL: OBSERVER — Sujeito (Subject).
 * Mantém a lista de observadores e os notifica a cada mudança de status.
 * O serviço não conhece os detalhes de e-mail, limpeza ou recepção: basta
 * inscrever um novo observador para adicionar um comportamento (aberto para
 * extensão, fechado para modificação).
 */
public class ReservaServico {

    private final ReservaRepositorio repositorio;
    private final List<ReservaObserver> observadores = new ArrayList<>();

    public ReservaServico(ReservaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public void inscrever(ReservaObserver o) { observadores.add(o); }

    public void desinscrever(ReservaObserver o) { observadores.remove(o); }

    private void notificar(Reserva r, StatusReserva anterior) {
        for (ReservaObserver o : observadores) {
            o.onStatusAlterado(r, anterior);
        }
    }

    public Reserva criar(Reserva r) {
        return repositorio.salvar(r);
    }

    public void confirmar(Long id)  { mudarStatus(id, StatusReserva.CONFIRMADA, StatusReserva.PENDENTE); }

    public void fazerCheckIn(Long id)  { mudarStatus(id, StatusReserva.CHECK_IN, StatusReserva.CONFIRMADA); }

    public void fazerCheckOut(Long id) { mudarStatus(id, StatusReserva.CHECK_OUT, StatusReserva.CHECK_IN); }

    public void cancelar(Long id) {
        mudarStatus(id, StatusReserva.CANCELADA, StatusReserva.PENDENTE, StatusReserva.CONFIRMADA);
    }

    private void mudarStatus(Long id, StatusReserva novo, StatusReserva... permitidos) {
        Reserva r = repositorio.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Reserva não encontrada: " + id));
        StatusReserva anterior = r.getStatus();
        boolean ok = false;
        for (StatusReserva p : permitidos) if (p == anterior) ok = true;
        if (!ok)
            throw new IllegalStateException("Não é possível ir de " + anterior + " para " + novo);
        r.setStatus(novo);
        repositorio.atualizar(r);
        notificar(r, anterior);
    }
}
