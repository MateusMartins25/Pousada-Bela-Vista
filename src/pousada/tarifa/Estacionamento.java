package pousada.tarifa;

/**
 * DECORATOR concreto: vaga de estacionamento — R$ 20,00 por noite.
 */
public class Estacionamento extends TarifaDecorator {

    private static final double VALOR_POR_NOITE = 20.0;

    public Estacionamento(Tarifa tarifa) {
        super(tarifa);
    }

    @Override
    protected double adicional(long noites, int pessoas) {
        return VALOR_POR_NOITE * noites;
    }

    @Override
    protected String nomeAdicional() {
        return "Estacionamento";
    }
}
