package pousada.observer;

import pousada.modelo.Reserva;
import pousada.modelo.StatusReserva;

/**
 * OBSERVER concreto: a recepção registra todas as mudanças num log.
 */
public class Recepcao implements ReservaObserver {

    @Override
    public void onStatusAlterado(Reserva r, StatusReserva anterior) {
        System.out.printf("   [Recepção] Reserva #%d (%s): %s -> %s%n",
                r.getId(), r.getHospede().getNome(), anterior, r.getStatus());
    }
}
