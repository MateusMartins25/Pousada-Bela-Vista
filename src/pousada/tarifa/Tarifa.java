package pousada.tarifa;

/**
 * PADRÃO ESTRUTURAL: DECORATOR — Componente.
 *
 * Interface comum entre a tarifa base e todos os adicionais. Cada adicional
 * "embrulha" outra Tarifa e acrescenta o próprio custo, permitindo combinar
 * serviços livremente em tempo de execução sem criar uma subclasse para cada
 * combinação (QuartoComCafeEEstacionamentoEPet...).
 */
public interface Tarifa {

    double calcular(long noites, int pessoas);

    String descricao();
}
