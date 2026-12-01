package pousada.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import pousada.tarifa.Cafe;
import pousada.tarifa.Estacionamento;
import pousada.tarifa.PetFriendly;
import pousada.tarifa.Tarifa;
import pousada.tarifa.TarifaDiaria;

public class Reserva {

    private Long id;
    private final Hospede hospede;
    private final Quarto quarto;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int numeroPessoas;
    private final boolean cafeDaManha;
    private final boolean estacionamento;
    private final boolean pet;
    private final String observacoes;
    private final Tarifa tarifa;
    private StatusReserva status;


    private Reserva(Builder b) {
        this.hospede = b.hospede;
        this.quarto = b.quarto;
        this.checkIn = b.checkIn;
        this.checkOut = b.checkOut;
        this.numeroPessoas = b.numeroPessoas;
        this.cafeDaManha = b.cafeDaManha;
        this.estacionamento = b.estacionamento;
        this.pet = b.pet;
        this.observacoes = b.observacoes;
        this.tarifa = b.tarifa;
        this.status = StatusReserva.PENDENTE;
    }

    public static Builder builder() {
        return new Builder();
    }

    public long getNoites() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double getValorTotal() {
        return tarifa.calcular(getNoites(), numeroPessoas);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Hospede getHospede() { return hospede; }
    public Quarto getQuarto() { return quarto; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getNumeroPessoas() { return numeroPessoas; }
    public boolean isCafeDaManha() { return cafeDaManha; }
    public boolean isEstacionamento() { return estacionamento; }
    public boolean isPet() { return pet; }
    public String getObservacoes() { return observacoes; }
    public Tarifa getTarifa() { return tarifa; }
    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva status) { this.status = status; }

    @Override
    public String toString() {
        return String.format(
                "Reserva[id=%d, hospede=%s, quarto=%d, %s -> %s (%d noite(s)), pessoas=%d, status=%s]%n"
                        + "        tarifa: %s%n"
                        + "        total : R$ %.2f%s",
                id, hospede.getNome(), quarto.getNumero(), checkIn, checkOut, getNoites(),
                numeroPessoas, status, tarifa.descricao(), getValorTotal(),
                observacoes == null ? "" : "\n        obs   : " + observacoes);
    }


    public static class Builder {
        private Hospede hospede;
        private Quarto quarto;
        private LocalDate checkIn;
        private LocalDate checkOut;
        private int numeroPessoas = 1;
        private boolean cafeDaManha;
        private boolean estacionamento;
        private boolean pet;
        private String observacoes;
        private Tarifa tarifa;

        private Builder() { }

        public Builder hospede(Hospede hospede) {
            this.hospede = hospede;
            return this;
        }

        public Builder quarto(Quarto quarto) {
            this.quarto = quarto;
            return this;
        }

        public Builder periodo(LocalDate checkIn, LocalDate checkOut) {
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            return this;
        }

        public Builder pessoas(int numeroPessoas) {
            this.numeroPessoas = numeroPessoas;
            return this;
        }

        public Builder comCafeDaManha() {
            this.cafeDaManha = true;
            return this;
        }

        public Builder comEstacionamento() {
            this.estacionamento = true;
            return this;
        }

        public Builder comPet() {
            this.pet = true;
            return this;
        }

        public Builder observacoes(String observacoes) {
            this.observacoes = observacoes;
            return this;
        }

        public Reserva build() {
            // ---- regra de negócio ----
            if (hospede == null) throw new IllegalStateException("Reserva precisa de um hóspede.");
            if (quarto == null) throw new IllegalStateException("Reserva precisa de um quarto.");
            if (checkIn == null || checkOut == null)
                throw new IllegalStateException("Informe o período (check-in e check-out).");
            if (!checkOut.isAfter(checkIn))
                throw new IllegalStateException("Check-out deve ser depois do check-in.");
            if (numeroPessoas < 1 || numeroPessoas > quarto.getTipo().getCapacidadeMaxima())
                throw new IllegalStateException(String.format(
                        "Quarto %s comporta no máximo %d pessoa(s).",
                        quarto.getTipo().getDescricao(), quarto.getTipo().getCapacidadeMaxima()));

            // ---- monta a tarifa com DECORATORS conforme os adicionais ----
            Tarifa t = new TarifaDiaria(quarto.getValorDiaria());
            if (cafeDaManha) t = new Cafe(t);
            if (estacionamento) t = new Estacionamento(t);
            if (pet) t = new PetFriendly(t);
            this.tarifa = t;

            return new Reserva(this);
        }
    }
}
