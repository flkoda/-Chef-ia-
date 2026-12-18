package chefai;

import java.util.ArrayList;
import java.util.List;

public class Usuario {
    private List<Ingrediente> despensa;
    private List<String> restricoesAlimentares;
    private String tipoRefeicao;

    public Usuario() {
        this.despensa = new ArrayList<>();
        this.restricoesAlimentares = new ArrayList<>();
        this.tipoRefeicao = "qualquer";
    }

    public List<Ingrediente> getDespensa() {
        return new ArrayList<>(despensa);
    }

    public void adicionarIngrediente(Ingrediente ing) {
        if (ing != null) {
            this.despensa.add(ing);
        }
    }

    public void limparDespensa() {
        this.despensa.clear();
    }

    public List<String> getRestricoesAlimentares() {
        return new ArrayList<>(restricoesAlimentares);
    }

    public void adicionarRestricao(String restricao) {
        if (restricao != null && !restricao.trim().isEmpty()) {
            this.restricoesAlimentares.add(restricao.trim().toLowerCase());
        }
    }

    public void removerRestricao(String restricao) {
        if (restricao != null) {
            this.restricoesAlimentares.remove(restricao.trim().toLowerCase());
        }
    }

    public String getTipoRefeicao() {
        return tipoRefeicao;
    }

    public void setTipoRefeicao(String tipoRefeicao) {
        this.tipoRefeicao = tipoRefeicao != null ? tipoRefeicao.trim().toLowerCase() : "qualquer";
    }
}
