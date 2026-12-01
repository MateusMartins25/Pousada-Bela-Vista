package pousada.tarifa;

/**
 * DECORATOR concreto: hospedagem de pet — taxa única de R$ 80,00.
 */
public class PetFriendly extends TarifaDecorator {

    private static final double TAXA_UNICA = 80.0;

    public PetFriendly(Tarifa tarifa) {
        super(tarifa);
    }

    @Override
    protected double adicional(long noites, int pessoas) {
        return TAXA_UNICA;
    }

    @Override
    protected String nomeAdicional() {
        return "Pet";
    }
}
