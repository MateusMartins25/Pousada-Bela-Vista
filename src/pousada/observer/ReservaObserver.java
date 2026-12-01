package pousada.observer;

import pousada.modelo.Reserva;
import pousada.modelo.StatusReserva;

/**
 * PADRÃO COMPORTAMENTAL: OBSERVER — Observador.
 *
 * Qualquer setor da pousada que precise reagir a mudanças de status de uma
 * reserva implementa esta interface e se inscreve no ReservaServico.
 */
public interface ReservaObserver {

    void onStatusAlterado(Reserva reserva, StatusReserva anterior);
}
