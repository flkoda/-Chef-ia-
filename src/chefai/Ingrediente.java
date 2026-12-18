package chefai;

public class Ingrediente {
    private String nome;
    private String quantidade;

    public Ingrediente(String nome, String quantidade) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do ingrediente não pode ser vazio.");
        }
        this.nome = nome.trim().toLowerCase();
        this.quantidade = quantidade != null ? quantidade.trim() : "";
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(String quantidade) {
        this.quantidade = quantidade;
    }

    @Override
    public String toString() {
        return nome + (quantidade.isEmpty() ? "" : " (" + quantidade + ")");
    }
}
