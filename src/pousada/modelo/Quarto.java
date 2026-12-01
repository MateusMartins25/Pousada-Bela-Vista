package pousada.modelo;

/**
 * Entidade do domínio: quarto/acomodação da pousada.
 */
public class Quarto {

    private Long id;
    private int numero;
    private TipoQuarto tipo;
    private double valorDiaria;

    public Quarto(int numero, TipoQuarto tipo, double valorDiaria) {
        this.numero = numero;
        this.tipo = tipo;
        this.valorDiaria = valorDiaria;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public TipoQuarto getTipo() { return tipo; }
    public void setTipo(TipoQuarto tipo) { this.tipo = tipo; }

    public double getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(double valorDiaria) { this.valorDiaria = valorDiaria; }

    @Override
    public String toString() {
        return String.format("Quarto[id=%d, numero=%d, tipo=%s, diaria=R$ %.2f]",
                id, numero, tipo.getDescricao(), valorDiaria);
    }
}
