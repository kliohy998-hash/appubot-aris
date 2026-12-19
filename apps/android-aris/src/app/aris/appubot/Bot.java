package app.aris.appubot;

/**
 * Um robo/agente do Aris, nos campos do Bot do AppuBot original
 * (packages/protocol/src/entities.ts, BotSchema): name, job, instructions,
 * providerId, modelId e color. Nesta adaptacao Android somam-se baseUrl e
 * apiKey, guardados somente neste aparelho, para a ligacao direta a um
 * provedor compativel com OpenAI configurado por um adulto.
 *
 * Nota de codificacao: os textos visiveis em portugues ficam em MainActivity;
 * aqui vaa apenas IDs, cores e catalogos de dados vindos do upstream.
 */
public class Bot {
    public String id = "";
    public String name = "Robô";
    public String job = "";
    public String instructions = "";
    public String providerId = "opencode";
    public String modelId = "big-pickle";
    public String baseUrl = "https://opencode.ai/zen/v1";
    public String apiKey = "";
    public String color = "#F28327";

    /** BOT_COLORS do upstream (entities.ts): a paleta dos robos, na mesma ordem. */
    public static final String[] BOT_COLORS = {
        "#FF4A5A", "#F28327", "#FFA826", "#16C47A", "#1FBFAE",
        "#2E8EFF", "#9A68FF", "#FF4FA8", "#A0764F", "#8E8E93"
    };
    public static final String[] BOT_COLOR_NAMES_PT = {
        "Vermelho", "Laranja", "Amarelo", "Verde", "Água-marinha",
        "Azul", "Roxo", "Rosa", "Marrom", "Cinza"
    };

    /** FREE_AGENT_ID e FREE_MODELS_PREFERRED do upstream (packages/protocol/src/freeModels.ts). */
    public static final String FREE_AGENT_ID = "opencode";
    public static final String[] FREE_MODELS_PREFERRED = {
        "opencode/big-pickle",
        "opencode/deepseek-v4.1-flash-free"
    };

    /**
     * Ligacoes diretas desta adaptacao (endereco compativel com OpenAI).
     * Nao sao os agentes ACP do AppuBot original: Claude Code, Codex, Cursor,
     * Grok e Copilot rodam no computador pareado (ver a tela Cerebros).
     */
    public static final String[] PRESET_LABELS = {
        "OpenCode Zen (começar aqui)",
        "OpenAI",
        "DeepSeek",
        "OpenRouter",
        "Personalizado"
    };
    public static final String[] PRESET_IDS = {
        "opencode", "openai", "deepseek", "openrouter", "custom"
    };
    public static final String[] PRESET_BASE_URLS = {
        "https://opencode.ai/zen/v1",
        "https://api.openai.com/v1",
        "https://api.deepseek.com/v1",
        "https://openrouter.ai/api/v1",
        ""
    };
    public static final String[] PRESET_MODELS = {
        "big-pickle", "gpt-4o-mini", "deepseek-chat", "openrouter/auto", ""
    };
    public static final boolean[] PRESET_KEY_OPTIONAL = {
        true, false, false, false, false
    };

    public static int presetIndexOf(String providerId) {
        for (int i = 0; i < PRESET_IDS.length; i++) {
            if (PRESET_IDS[i].equals(providerId)) return i;
        }
        return -1;
    }

    public static boolean keyOptionalFor(String providerId) {
        int i = presetIndexOf(providerId);
        return i >= 0 && PRESET_KEY_OPTIONAL[i];
    }

    public static int colorIndexOf(String hex) {
        for (int i = 0; i < BOT_COLORS.length; i++) {
            if (BOT_COLORS[i].equalsIgnoreCase(hex)) return i;
        }
        return 1;
    }

    /**
     * Cerebros built-in do AppuBot original: ids do comentario de ProviderSchema
     * em entities.ts ('claude-code' | 'codex' | 'cursor' | 'grok' | 'copilot' |
     * 'opencode' | custom) e das marcas em chat-core providers.ts. No original
     * eles rodam como agentes ACP no computador da pessoa ou na nuvem pareada.
     */
    public static final String[][] BUILTIN_BRAINS = {
        {"claude-code", "Claude Code"},
        {"codex", "Codex"},
        {"cursor", "Cursor"},
        {"grok", "Grok"},
        {"copilot", "GitHub Copilot"},
        {"opencode", "OpenCode"}
    };
}
