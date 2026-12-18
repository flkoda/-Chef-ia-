# ChefAI - Sugestor de Receitas Inteligente

Sistema desenvolvido em **Java** (compatível com BlueJ, VS Code, IntelliJ e terminal) para sugestão de receitas rápidas com base nos ingredientes da despensa, comunicando-se via **HTTP + JSON** com um LLM local (Jan ou LM Studio).

## Estrutura da Pasta

```text
chefai/
├── .gitignore
├── config.example.properties
├── config.properties
├── README.md
└── src/
    └── chefai/
        ├── ChefAI.java
        ├── ConfigLoader.java
        ├── Ingrediente.java
        ├── LLMClient.java
        ├── LLMException.java
        ├── Receita.java
        ├── SugestorBase.java
        ├── SugestorRapido.java
        ├── SugestorSaudavel.java
        └── Usuario.java
```

## Como Executar

### 1. Pré-requisitos
- **Java JDK 11** ou superior.
- **Gson** (`gson-2.10.1.jar` ou superior) baixado do Maven Central.
- Servidor de LLM local ativo:
  - **Jan** (`http://127.0.0.1:1337/v1`) ou **LM Studio** (`http://localhost:1234/v1`).

### 2. Configuração
Edite o arquivo `config.properties` na raiz da pasta `chefai/` ajustando `llm.baseUrl`, `llm.apiKey` e `llm.model` de acordo com o modelo carregado no seu servidor local.

### 3. Compilação e Execução via Terminal
Coloque o arquivo `gson-*.jar` em uma pasta `libs/` dentro de `chefai/` e execute:

**Linux / macOS:**
```bash
mkdir -p out
javac -cp "libs/*" -d out src/chefai/*.java
java -cp "out:libs/*" chefai.ChefAI
```

**Windows (PowerShell / CMD):**
```cmd
mkdir out
javac -cp "libs\*" -d out src\chefai\*.java
java -cp "out;libs\*" chefai.ChefAI
```

### 4. Execução no BlueJ
1. Crie um novo projeto ou abra a pasta `chefai/src`.
2. Adicione o `.jar` do **Gson** em `Tools -> Preferences -> Libraries` (ou crie a pasta `+libs` dentro do projeto e coloque o `.jar` lá).
3. Copie `config.properties` para a pasta do projeto.
4. Compile e execute `void main(String[] args)` na classe `ChefAI`.
