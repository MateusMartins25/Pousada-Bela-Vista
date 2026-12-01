package pousada.repositorio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pousada.banco.BancoDeDados;
import pousada.modelo.Hospede;

public class HospedeRepositorio implements Repositorio<Hospede> {

    private final BancoDeDados banco = BancoDeDados.getInstance();
    private final Map<Long, Hospede> tabela = banco.getHospedes();

    @Override
    public Hospede salvar(Hospede h) {
        boolean cpfDuplicado = tabela.values().stream().anyMatch(o -> o.getCpf().equals(h.getCpf()));
        if (cpfDuplicado) throw new IllegalArgumentException("Já existe hóspede com CPF " + h.getCpf());
        h.setId(banco.proximoIdHospede());
        tabela.put(h.getId(), h);
        return h;
    }

    @Override
    public Optional<Hospede> buscarPorId(Long id) {
        return Optional.ofNullable(tabela.get(id));
    }

    @Override
    public List<Hospede> listarTodos() {
        return new ArrayList<>(tabela.values());
    }

    @Override
    public Hospede atualizar(Hospede h) {
        if (h.getId() == null || !tabela.containsKey(h.getId()))
            throw new IllegalArgumentException("Hóspede não encontrado: " + h.getId());
        tabela.put(h.getId(), h);
        return h;
    }

    @Override
    public boolean remover(Long id) {
        boolean temReserva = banco.getReservas().values().stream()
                .anyMatch(r -> r.getHospede().getId().equals(id));
        if (temReserva)
            throw new IllegalStateException("Hóspede " + id + " possui reservas e não pode ser removido.");
        return tabela.remove(id) != null;
    }
}
