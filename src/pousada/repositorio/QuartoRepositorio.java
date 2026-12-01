package pousada.repositorio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pousada.banco.BancoDeDados;
import pousada.modelo.Quarto;

public class QuartoRepositorio implements Repositorio<Quarto> {

    private final BancoDeDados banco = BancoDeDados.getInstance();
    private final Map<Long, Quarto> tabela = banco.getQuartos();

    @Override
    public Quarto salvar(Quarto q) {
        boolean numeroDuplicado = tabela.values().stream().anyMatch(o -> o.getNumero() == q.getNumero());
        if (numeroDuplicado) throw new IllegalArgumentException("Já existe o quarto nº " + q.getNumero());
        q.setId(banco.proximoIdQuarto());
        tabela.put(q.getId(), q);
        return q;
    }

    @Override
    public Optional<Quarto> buscarPorId(Long id) {
        return Optional.ofNullable(tabela.get(id));
    }

    @Override
    public List<Quarto> listarTodos() {
        return new ArrayList<>(tabela.values());
    }

    @Override
    public Quarto atualizar(Quarto q) {
        if (q.getId() == null || !tabela.containsKey(q.getId()))
            throw new IllegalArgumentException("Quarto não encontrado: " + q.getId());
        tabela.put(q.getId(), q);
        return q;
    }

    @Override
    public boolean remover(Long id) {
        boolean temReserva = banco.getReservas().values().stream()
                .anyMatch(r -> r.getQuarto().getId().equals(id));
        if (temReserva)
            throw new IllegalStateException("Quarto " + id + " possui reservas e não pode ser removido.");
        return tabela.remove(id) != null;
    }
}
