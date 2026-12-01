package pousada.tarifa;

/**
 * DECORATOR — Componente concreto: o valor da diária do quarto.
 */
public class TarifaDiaria implements Tarifa {

    private final double valorDiaria;

    public TarifaDiaria(double valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    @Override
    public double calcular(long noites, int pessoas) {
        return valorDiaria * noites;
    }

    @Override
    public String descricao() {
        return String.format("Diária R$ %.2f", valorDiaria);
    }
}
