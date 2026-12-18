package chefai;

import java.util.List;
import java.util.Scanner;

public class ChefAI {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Usuario usuario = new Usuario();
        LLMClient client;

        System.out.println("=================================================");
        System.out.println("    ChefAI - Sugestor de Receitas Inteligente    ");
        System.out.println("=================================================");

        try {
            client = new LLMClient();
        } catch (Exception e) {
            System.out.println("\nERRO CRÍTICO DE CONFIGURAÇÃO:");
            System.out.println(e.getMessage());
            System.out.println("Certifique-se de ter o arquivo config.properties na pasta raiz ou no classpath.");
            return;
        }

        SugestorBase sugestor = new SugestorRapido(client);

        boolean executando = true;
        while (executando) {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1. Adicionar ingrediente à despensa");
            System.out.println("2. Visualizar despensa");
            System.out.println("3. Limpar despensa");
            System.out.println("4. Configurar restrições alimentares e tipo de refeição");
            System.out.println("5. Escolher perfil do sugestor (Atual: " + sugestor.getTipoSugestor() + ")");
            System.out.println("6. GERAR 3 SUGESTÕES DE RECEITAS");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1":
                    System.out.print("Nome do ingrediente: ");
                    String nome = scanner.nextLine();
                    System.out.print("Quantidade aproximada (ex: 2 unidades, 200g, um pouco): ");
                    String quant = scanner.nextLine();
                    try {
                        usuario.adicionarIngrediente(new Ingrediente(nome, quant));
                        System.out.println("[OK] Ingrediente adicionado!");
                    } catch (IllegalArgumentException e) {
                        System.out.println("[Erro] " + e.getMessage());
                    }
                    break;

                case "2":
                    System.out.println("\n--- ITENS NA DESPENSA ---");
                    List<Ingrediente> despensa = usuario.getDespensa();
                    if (despensa.isEmpty()) {
                        System.out.println("(Despensa vazia)");
                    } else {
                        for (Ingrediente ing : despensa) {
                            System.out.println("- " + ing);
                        }
                    }
                    break;

                case "3":
                    usuario.limparDespensa();
                    System.out.println("[OK] Despensa limpa!");
                    break;

                case "4":
                    System.out.println("\n--- CONFIGURAÇÕES DO USUÁRIO ---");
                    System.out.print("Tipo de refeição (atual: " + usuario.getTipoRefeicao() + ") [Deixe em branco para manter]: ");
                    String refeicao = scanner.nextLine().trim();
                    if (!refeicao.isEmpty()) {
                        usuario.setTipoRefeicao(refeicao);
                    }

                    System.out.println("Restrições atuais: " + usuario.getRestricoesAlimentares());
                    System.out.print("Deseja adicionar restrição? (ex: sem lactose, vegetariano, sem glúten) [vazio para pular]: ");
                    String rest = scanner.nextLine().trim();
                    if (!rest.isEmpty()) {
                        usuario.adicionarRestricao(rest);
                        System.out.println("[OK] Restrição adicionada!");
                    }
                    break;

                case "5":
                    System.out.println("\nEscolha o sugestor:");
                    System.out.println("1 - Sugestor Rápido (Praticidade e tempo mínimo)");
                    System.out.println("2 - Sugestor Saudável (Equilibrado e nutritivo)");
                    System.out.print("Opção: ");
                    String opSug = scanner.nextLine().trim();
                    if ("1".equals(opSug)) {
                        sugestor = new SugestorRapido(client);
                        System.out.println("[OK] Sugestor Rápido ativado!");
                    } else if ("2".equals(opSug)) {
                        sugestor = new SugestorSaudavel(client);
                        System.out.println("[OK] Sugestor Saudável ativado!");
                    } else {
                        System.out.println("Opção inválida.");
                    }
                    break;

                case "6":
                    System.out.println("\nConsultando LLM local e gerando 3 sugestões...");
                    try {
                        long tempoInicio = System.currentTimeMillis();
                        List<Receita> receitas = sugestor.sugerir(usuario);
                        long duracao = (System.currentTimeMillis() - tempoInicio) / 1000;

                        System.out.println("\n=================================================");
                        System.out.println("        SUGESTÕES DE RECEITAS ENCONTRADAS (" + duracao + "s)");
                        System.out.println("=================================================\n");

                        for (int i = 0; i < receitas.size(); i++) {
                            System.out.println("--- SUGESTÃO #" + (i + 1) + " ---");
                            System.out.println(receitas.get(i));
                            System.out.println("-------------------------------------------------\n");
                        }
                    } catch (LLMException e) {
                        System.out.println("\nERRO AO GERAR RECEITAS:");
                        System.out.println(e.getMessage());
                        System.out.println("\n[Dica] Certifique-se de que o Jan ou LM Studio está aberto, o modelo carregado e a porta API ativa.");
                    }
                    break;

                case "0":
                    executando = false;
                    System.out.println("Até a próxima aventura culinária com o ChefAI!");
                    break;

                default:
                    System.out.println("Opção inválida, tente novamente.");
            }
        }
        scanner.close();
    }
}
