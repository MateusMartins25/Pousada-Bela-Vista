package pousada.observer;

import pousada.modelo.Reserva;
import pousada.modelo.StatusReserva;



public class NotificadorEmail implements ReservaObserver {

    @Override
    public void onStatusAlterado(Reserva r, StatusReserva anterior) {
        String msg;
        switch (r.getStatus()) {
            case CONFIRMADA: msg = String.format("Sua reserva #%d foi confirmada! Total R$ %.2f",
                    r.getId(), r.getValorTotal()); break;
            case CANCELADA:  msg = "Sua reserva #" + r.getId() + " foi cancelada."; break;
            case CHECK_OUT:  msg = "Obrigado pela estadia, volte sempre!"; break;
            default: return; 
        }
        System.out.printf("   [E-mail -> %s] %s%n", r.getHospede().getEmail(), msg);
    }
}
