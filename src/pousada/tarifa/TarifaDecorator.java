package pousada.tarifa;

/**
 * DECORATOR — Decorador abstrato: guarda a referência à tarifa embrulhada
 * e delega a ela; as subclasses somam o próprio valor.
 */
public abstract class TarifaDecorator implements Tarifa {

    protected final Tarifa tarifa;

    protected TarifaDecorator(Tarifa tarifa) {
        this.tarifa = tarifa;
    }

    @Override
    public double calcular(long noites, int pessoas) {
        return tarifa.calcular(noites, pessoas) + adicional(noites, pessoas);
    }

    @Override
    public String descricao() {
        return tarifa.descricao() + " + " + nomeAdicional();
    }

    protected abstract double adicional(long noites, int pessoas);

    protected abstract String nomeAdicional();
}
