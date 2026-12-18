package chefai;

public class SugestorSaudavel extends SugestorBase {

    public SugestorSaudavel(LLMClient llm) {
        super(llm);
    }

    @Override
    public String getTipoSugestor() {
        return "Sugestor Saudável (Foco em nutrição, frescor e equilíbrio)";
    }

    @Override
    protected String getSystemPrompt() {
        return "Você é o ChefAI, um assistente culinário especializado em receitas saudáveis, nutritivas e equilibradas. "
                + "Seu foco é priorizar ingredientes naturais, técnicas de cozimento leves (grelhados, cozidos, assados), "
                + "baixo teor de gordura saturada e adição de vegetais/fibras, sempre respeitando o limite de 30 minutos. "
                + "Respeite rigidamente restrições alimentares informadas. "
                + "Responda EXCLUSIVAMENTE em formato JSON estruturado conforme solicitado. Sem conversas, sem introduções.";
    }
}
