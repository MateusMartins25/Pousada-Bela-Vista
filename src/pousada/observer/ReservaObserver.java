package pousada.observer;

import pousada.modelo.Reserva;
import pousada.modelo.StatusReserva;


public interface ReservaObserver {

    void onStatusAlterado(Reserva reserva, StatusReserva anterior);
}
