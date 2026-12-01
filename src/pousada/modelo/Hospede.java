package pousada.modelo;

/**
 * Entidade do domínio: pessoa que se hospeda na pousada.
 */
public class Hospede {

    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private String telefone;

    public Hospede(String nome, String cpf, String email, String telefone) {
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.telefone = telefone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    @Override
    public String toString() {
        return String.format("Hospede[id=%d, nome=%s, cpf=%s, email=%s, tel=%s]",
                id, nome, cpf, email, telefone);
    }
}
