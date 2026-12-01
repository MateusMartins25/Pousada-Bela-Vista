package pousada.modelo;

public enum TipoQuarto {
    STANDARD("Standard", 2),
    LUXO("Luxo", 3),
    CHALE("Chalé", 4);

    private final String descricao;
    private final int capacidadeMaxima;

    TipoQuarto(String descricao, int capacidadeMaxima) {
        this.descricao = descricao;
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public String getDescricao() { return descricao; }
    public int getCapacidadeMaxima() { return capacidadeMaxima; }
}
