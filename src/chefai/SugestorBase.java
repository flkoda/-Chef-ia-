package chefai;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public abstract class SugestorBase {
    protected final LLMClient llm;
    protected final Gson gson;

    public SugestorBase(LLMClient llm) {
        this.llm = llm;
        this.gson = new Gson();
    }

    public abstract String getTipoSugestor();
    protected abstract String getSystemPrompt();

    public List<Receita> sugerir(Usuario usuario) throws LLMException {
        if (usuario.getDespensa().isEmpty()) {
            throw new LLMException("A despensa está vazia! Adicione ingredientes antes de pedir sugestões.");
        }

        List<Receita> resultado = new ArrayList<>();
        String[] focos = {
                "a receita mais rápida possível com os ingredientes disponíveis",
                "uma receita que use a maior quantidade possível dos ingredientes disponíveis",
                "uma variação criativa e diferente das duas anteriores"
        };

        for (String foco : focos) {
            String promptUsuario = montarPromptUsuario(usuario, foco);
            String resp = llm.chat(getSystemPrompt(), promptUsuario);
            Receita receita = parsearUmaReceita(resp);
            if (receita != null) {
                resultado.add(receita);
            }
        }
        return resultado;
    }

    protected String montarPromptUsuario(Usuario usuario, String foco) {
        StringBuilder sb = new StringBuilder();
        sb.append("Foco exigido: ").append(foco).append(".\n\n");
        sb.append("Ingredientes disponíveis na despensa:\n");
        for (Ingrediente ing : usuario.getDespensa()) {
            sb.append("- ").append(ing.getNome()).append(" (").append(ing.getQuantidade()).append(")\n");
        }

        if (!usuario.getRestricoesAlimentares().isEmpty()) {
            sb.append("\nRESTRIÇÕES ALIMENTARES IMPORTANTES (OBRIGATÓRIO RESPEITAR):\n");
            for (String rest : usuario.getRestricoesAlimentares()) {
                sb.append("- ").append(rest).append("\n");
            }
        }

        sb.append("\nRefeição desejada: ").append(usuario.getTipoRefeicao()).append("\n");
        sb.append("Tempo limite: 30 minutos.\n\n");
        sb.append("Responda estritamente no seguinte formato JSON, sem texto fora do JSON:\n");
        sb.append("{\n");
        sb.append("  \"nome\": \"Nome da Receita\",\n");
        sb.append("  \"tempoPreparoMinutos\": 20,\n");
        sb.append("  \"ingredientes\": [\n");
        sb.append("    {\"nome\": \"ingrediente 1\", \"quantidade\": \"quantidade\"},\n");
        sb.append("    {\"nome\": \"ingrediente 2\", \"quantidade\": \"quantidade\"}\n");
        sb.append("  ],\n");
        sb.append("  \"modoPreparo\": [\n");
        sb.append("    \"Passo 1...\",\n");
        sb.append("    \"Passo 2...\",\n");
        sb.append("    \"Passo 3...\",\n");
        sb.append("    \"Passo 4...\"\n");
        sb.append("  ]\n");
        sb.append("}\n");
        sb.append("Exigência: No máximo 4 passos curtos no modo de preparo. Use quantidades exatas e curtas.");

        return sb.toString();
    }

    protected Receita parsearUmaReceita(String jsonStr) {
        String jsonLimpo = jsonStr.trim();
        if (jsonLimpo.startsWith("```")) {
            int firstBrace = jsonLimpo.indexOf("{");
            int lastBrace = jsonLimpo.lastIndexOf("}");
            if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
                jsonLimpo = jsonLimpo.substring(firstBrace, lastBrace + 1);
            }
        }

        try {
            return gson.fromJson(jsonLimpo, Receita.class);
        } catch (JsonSyntaxException e) {
            System.err.println("[Aviso] JSON corrompido ou truncado. Tentando reparar...");
            String reparado = tentarFecharJson(jsonLimpo);
            try {
                return gson.fromJson(reparado, Receita.class);
            } catch (Exception ex) {
                System.err.println("[Erro] Não foi possível recuperar a receita mesmo após reparo.");
                return criarReceitaFallback();
            }
        }
    }

    protected String tentarFecharJson(String raw) {
        String s = raw.trim();

        while (s.endsWith(",") || s.endsWith(":") || s.endsWith("[")) {
            s = s.substring(0, s.length() - 1).trim();
        }

        Stack<Character> stack = new Stack<>();
        boolean inString = false;
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) {
                inString = !inString;
            }
            if (!inString) {
                if (c == '{' || c == '[') {
                    stack.push(c);
                } else if (c == '}' || c == ']') {
                    if (!stack.isEmpty()) {
                        char open = stack.peek();
                        if ((c == '}' && open == '{') || (c == ']' && open == '[')) {
                            stack.pop();
                        }
                    }
                }
            }
            sb.append(c);
        }

        if (inString) {
            sb.append('"');
        }

        while (!stack.isEmpty()) {
            char open = stack.pop();
            if (open == '[') {
                sb.append(']');
            } else if (open == '{') {
                sb.append('}');
            }
        }

        return sb.toString();
    }

    private Receita criarReceitaFallback() {
        Receita r = new Receita();
        r.setNome("Receita Rápida Improvisada (Parcial)");
        r.setTempoPreparoMinutos(15);
        r.adicionarIngrediente(new Ingrediente("Ingredientes da despensa", "a gosto"));
        List<String> passos = new ArrayList<>();
        passos.add("Misture os ingredientes disponíveis na frigideira.");
        passos.add("Cozinhe em fogo médio por 10 minutos.");
        r.setModoPreparo(passos);
        return r;
    }
}
