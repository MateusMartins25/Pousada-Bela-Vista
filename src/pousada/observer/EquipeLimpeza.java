package pousada.observer;

import pousada.modelo.Reserva;
import pousada.modelo.StatusReserva;

/**
 * OBSERVER concreto: a governança é avisada quando o quarto precisa de limpeza.
 */
public class EquipeLimpeza implements ReservaObserver {

    @Override
    public void onStatusAlterado(Reserva r, StatusReserva anterior) {
        if (r.getStatus() == StatusReserva.CHECK_OUT) {
            System.out.printf("   [Limpeza] Quarto %d liberado — iniciar higienização.%n",
                    r.getQuarto().getNumero());
        }
    }
}
