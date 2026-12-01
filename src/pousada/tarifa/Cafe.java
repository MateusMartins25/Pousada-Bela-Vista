package pousada.tarifa;

/**
 * DECORATOR concreto: café da manhã — R$ 35,00 por pessoa por noite.
 */
public class Cafe extends TarifaDecorator {

    private static final double VALOR_POR_PESSOA = 35.0;

    public Cafe(Tarifa tarifa) {
        super(tarifa);
    }

    @Override
    protected double adicional(long noites, int pessoas) {
        return VALOR_POR_PESSOA * pessoas * noites;
    }

    @Override
    protected String nomeAdicional() {
        return "Café da manhã";
    }
}
