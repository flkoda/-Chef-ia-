package chefai;

public class SugestorRapido extends SugestorBase {

    public SugestorRapido(LLMClient llm) {
        super(llm);
    }

    @Override
    public String getTipoSugestor() {
        return "Sugestor Rápido (Pratos expressos em até 20-30 min)";
    }

    @Override
    protected String getSystemPrompt() {
        return "Você é o ChefAI, um assistente culinário especializado em receitas rápidas, fáceis e eficientes. "
                + "Seu foco principal é a AGILIDADE e praticidade no preparo. "
                + "Forneça receitas que demandem pouco tempo de cozimento, pouca louça e sejam realistas para o dia a dia. "
                + "Utilize preferencialmente os ingredientes informados. "
                + "Responda EXCLUSIVAMENTE em formato JSON estruturado conforme solicitado. Sem conversas, sem introduções.";
    }
}
