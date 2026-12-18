package chefai;

import java.util.ArrayList;
import java.util.List;

public class Receita {
    private String nome;
    private List<Ingrediente> ingredientes;
    private List<String> modoPreparo;
    private int tempoPreparoMinutos;

    public Receita() {
        this.ingredientes = new ArrayList<>();
        this.modoPreparo = new ArrayList<>();
    }

    public Receita(String nome, List<Ingrediente> ingredientes, List<String> modoPreparo, int tempoPreparoMinutos) {
        this.nome = nome;
        this.ingredientes = ingredientes != null ? new ArrayList<>(ingredientes) : new ArrayList<>();
        this.modoPreparo = modoPreparo != null ? new ArrayList<>(modoPreparo) : new ArrayList<>();
        this.tempoPreparoMinutos = tempoPreparoMinutos;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<Ingrediente> getIngredientes() {
        return new ArrayList<>(ingredientes);
    }

    public void setIngredientes(List<Ingrediente> ingredientes) {
        this.ingredientes = ingredientes != null ? new ArrayList<>(ingredientes) : new ArrayList<>();
    }

    public void adicionarIngrediente(Ingrediente ing) {
        if (ing != null) {
            this.ingredientes.add(ing);
        }
    }

    public List<String> getModoPreparo() {
        return new ArrayList<>(modoPreparo);
    }

    public void setModoPreparo(List<String> modoPreparo) {
        this.modoPreparo = modoPreparo != null ? new ArrayList<>(modoPreparo) : new ArrayList<>();
    }

    public int getTempoPreparoMinutos() {
        return tempoPreparoMinutos;
    }

    public void setTempoPreparoMinutos(int tempoPreparoMinutos) {
        this.tempoPreparoMinutos = tempoPreparoMinutos;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("RECEITA: ").append(nome != null ? nome.toUpperCase() : "SEM NOME").append("\n");
        sb.append("Tempo estimado: ").append(tempoPreparoMinutos).append(" minutos\n");
        sb.append("Ingredientes:\n");
        if (ingredientes != null) {
            for (Ingrediente ing : ingredientes) {
                sb.append("   - ").append(ing.toString()).append("\n");
            }
        }
        sb.append("Modo de Preparo:\n");
        if (modoPreparo != null) {
            for (int i = 0; i < modoPreparo.size(); i++) {
                sb.append("   ").append(i + 1).append(". ").append(modoPreparo.get(i)).append("\n");
            }
        }
        return sb.toString();
    }
}
