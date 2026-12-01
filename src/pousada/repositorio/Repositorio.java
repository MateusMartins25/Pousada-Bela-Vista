package pousada.repositorio;

import java.util.List;
import java.util.Optional;


public interface Repositorio<T> {

    T salvar(T entidade);                 // Create

    Optional<T> buscarPorId(Long id);     // Read

    List<T> listarTodos();                // Read

    T atualizar(T entidade);              // Update

    boolean remover(Long id);             // Delete
}
