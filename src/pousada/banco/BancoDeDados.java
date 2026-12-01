package pousada.banco;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import pousada.modelo.Hospede;
import pousada.modelo.Quarto;
import pousada.modelo.Reserva;

public final class BancoDeDados {

    private final Map<Long, Hospede> hospedes = new LinkedHashMap<>();
    private final Map<Long, Quarto> quartos = new LinkedHashMap<>();
    private final Map<Long, Reserva> reservas = new LinkedHashMap<>();

    private final AtomicLong seqHospede = new AtomicLong();
    private final AtomicLong seqQuarto = new AtomicLong();
    private final AtomicLong seqReserva = new AtomicLong();

    private BancoDeDados() {
        System.out.println("[Singleton] BancoDeDados criado (isso deve aparecer só uma vez).");
    }

    private static class Holder {
        private static final BancoDeDados INSTANCIA = new BancoDeDados();
    }

    public static BancoDeDados getInstance() {
        return Holder.INSTANCIA;
    }

    public Map<Long, Hospede> getHospedes() { return hospedes; }
    public Map<Long, Quarto> getQuartos() { return quartos; }
    public Map<Long, Reserva> getReservas() { return reservas; }

    public long proximoIdHospede() { return seqHospede.incrementAndGet(); }
    public long proximoIdQuarto() { return seqQuarto.incrementAndGet(); }
    public long proximoIdReserva() { return seqReserva.incrementAndGet(); }
}
