package app.aris.appubot;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

/**
 * Aris: adaptacao Android do AppuBot (sarthakguptadev/AppuBot, Apache-2.0).
 * Robos e conversas ficam so neste aparelho; o chat direto so chama o
 * provedor configurado por um adulto no aparelho. Nada de botao decorativo:
 * cada botao executa a acao local ou de rede escrita no seu rotulo.
 */
public class MainActivity extends Activity {
    private Store store;
    private LinearLayout content;
    private ScrollView scroll;
    private Button[] navButtons = new Button[4];
    private boolean sending = false;

    public static native int nativeVersion();
    static {
        try { System.loadLibrary("arisnative"); } catch (Throwable ignored) { }
    }

    private static final int NAV_BOTS = 0;
    private static final int NAV_BRAINS = 1;
    private static final int NAV_COMPUTER = 2;
    private static final int NAV_ABOUT = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F6F7FB"));

        TextView header = text("Aris", 28, true, Color.WHITE);
        header.setBackgroundColor(Color.parseColor("#17202E"));
        header.setPadding(dp(18), dp(14), dp(18), dp(4));
        root.addView(header);
        TextView sub = text("seus robôs, no celular", 14, false, Color.parseColor("#C9D4E3"));
        sub.setBackgroundColor(Color.parseColor("#17202E"));
        sub.setPadding(dp(18), 0, dp(18), dp(12));
        root.addView(sub);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(dp(8), dp(8), dp(8), dp(4));
        String[] labels = {"Robôs", "Cérebros", "Computador", "Sobre"};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setTextSize(13);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (idx == NAV_BOTS) showBots();
                    else if (idx == NAV_BRAINS) showBrains();
                    else if (idx == NAV_COMPUTER) showComputer();
                    else showAbout();
                }
            });
            navButtons[i] = b;
            nav.addView(b);
        }
        root.addView(nav);

        scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(10), dp(16), dp(24));
        scroll.addView(content);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scroll.setLayoutParams(slp);
        root.addView(scroll);

        setContentView(root);
        showBots();
    }

    private void setNavActive(int idx) {
        for (int i = 0; i < navButtons.length; i++) {
            if (navButtons[i] == null) continue;
            navButtons[i].setTextColor(i == idx ? Color.parseColor("#B45309") : Color.parseColor("#334155"));
        }
    }

    private void showBots() {
        setNavActive(NAV_BOTS);
        content.removeAllViews();
        content.addView(text("Robôs", 24, true, Color.parseColor("#111827")));
        content.addView(text("Robôs e conversas guardados só neste celular. Para um robô responder, "
            + "um adulto precisa configurar provedor, modelo e (quando o provedor exige) chave só aqui "
            + "no aparelho. Nenhuma chave vem embutida no app.", 14, false, Color.parseColor("#475569")));
        Button novo = button("+ Novo robô", new View.OnClickListener() {
            public void onClick(View v) { showBotForm(null); }
        });
        content.addView(novo);

        List<Bot> bots = store.listBots();
        if (bots.isEmpty()) {
            content.addView(sp(10));
            content.addView(text("Nenhum robô ainda. Toque em “+ Novo robô” para criar o primeiro.", 15, false, Color.parseColor("#475569")));
            return;
        }
        for (final Bot b : bots) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(cardBg(Color.WHITE, Color.parseColor("#E2E8F0")));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0, dp(12), 0, 0);
            card.setLayoutParams(clp);

            String title = b.name == null || b.name.length() == 0 ? "Robô" : b.name;
            TextView nameLine = text("●  " + title, 18, true, Color.parseColor("#111827"));
            try { nameLine.setTextColor(Color.parseColor("#111827")); } catch (Exception ignored) { }
            card.addView(nameLine);
            if (b.job != null && b.job.trim().length() > 0)
                card.addView(text(b.job, 14, false, Color.parseColor("#334155")));
            String prov = presetLabel(b.providerId);
            String model = b.modelId == null || b.modelId.trim().length() == 0 ? "sem modelo" : b.modelId.trim();
            String keyLine = b.apiKey != null && b.apiKey.length() > 0
                ? "chave salva só neste aparelho" : "sem chave salva";
            card.addView(text(prov + " · " + model + " · " + keyLine, 13, false, Color.parseColor("#64748B")));

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(button("Conversar", new View.OnClickListener() {
                public void onClick(View v) { showChat(b.id); }
            }), weightLp());
            row.addView(button("Editar", new View.OnClickListener() {
                public void onClick(View v) { showBotForm(b.id); }
            }), weightLp());
            row.addView(button("Apagar", new View.OnClickListener() {
                public void onClick(View v) { confirmDeleteBot(b); }
            }), weightLp());
            card.addView(row);
            content.addView(card);
        }
    }

    private void confirmDeleteBot(final Bot b) {
        new AlertDialog.Builder(this)
            .setTitle("Apagar este robô?")
            .setMessage("Apaga “" + b.name + "” e a conversa dele guardada neste celular. Não tem volta.")
            .setPositiveButton("Apagar", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    store.deleteBot(b.id);
                    Toast.makeText(MainActivity.this, "Robô apagado.", Toast.LENGTH_SHORT).show();
                    showBots();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void showBotForm(String botId) {
        setNavActive(NAV_BOTS);
        content.removeAllViews();
        final Bot existing = botId == null ? null : store.findBot(botId);
        if (botId != null && existing == null) { showBots(); return; }
        final Bot base = existing == null ? new Bot() : existing;

        content.addView(text(existing == null ? "Novo robô" : "Editar robô", 24, true, Color.parseColor("#111827")));
        content.addView(text("Nome e trabalho são como no AppuBot original. O endereço, o modelo e a chave "
            + "abaixo são desta adaptação: um adulto digita só aqui no aparelho, e a chave fica só aqui.", 14, false, Color.parseColor("#475569")));

        final EditText nameF = field("Nome do robô", base.name == null ? "" : base.name, false, false);
        content.addView(label("Nome"));
        content.addView(nameF);
        final EditText jobF = field("Ex.: organiza minhas ideias", base.job == null ? "" : base.job, false, false);
        content.addView(label("Trabalho (uma linha)"));
        content.addView(jobF);
        final EditText instF = field("Instruções para o robô (opcional)", base.instructions == null ? "" : base.instructions, true, false);
        content.addView(label("Instruções"));
        content.addView(instF);

        content.addView(label("Provedor (ligação direta desta adaptação)"));
        final Spinner provS = new Spinner(this);
        ArrayAdapter<String> provAdapter = new ArrayAdapter<String>(this,
            android.R.layout.simple_spinner_item, Bot.PRESET_LABELS);
        provAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        provS.setAdapter(provAdapter);

        final EditText baseF = field("Endereço do provedor", base.baseUrl == null ? "" : base.baseUrl, false, false);
        final EditText modelF = field("Modelo", base.modelId == null ? "" : base.modelId, false, false);
        final boolean[] firstProv = {true};
        provS.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                if (firstProv[0]) { firstProv[0] = false; return; }
                baseF.setText(Bot.PRESET_BASE_URLS[pos]);
                modelF.setText(Bot.PRESET_MODELS[pos]);
            }
            public void onNothingSelected(AdapterView<?> p) { }
        });
        int pi = Bot.presetIndexOf(base.providerId);
        provS.setSelection(pi >= 0 ? pi : 0);
        content.addView(provS);
        content.addView(text("Claude Code, Codex, Cursor, Grok e Copilot do AppuBot original rodam como "
            + "agentes no computador pareado — veja a tela Cérebros. Aqui o chat chama um endereço "
            + "compatível com OpenAI configurado neste aparelho.", 13, false, Color.parseColor("#64748B")));
        content.addView(label("Endereço do provedor"));
        content.addView(baseF);
        content.addView(label("Modelo"));
        content.addView(modelF);
        content.addView(text("Preferidos do OpenCode no AppuBot original (freeModels.ts): "
            + Bot.FREE_MODELS_PREFERRED[0] + " e " + Bot.FREE_MODELS_PREFERRED[1] + ". "
            + "O provedor pode recusar modelo ou pedir chave; o app mostra o erro real.", 13, false, Color.parseColor("#64748B")));

        final EditText keyF = field(existing == null
            ? "Chave de API (só neste aparelho)"
            : "Chave já salva aqui — digite só para trocar", "", false, true);
        content.addView(label("Chave de API"));
        content.addView(keyF);
        content.addView(text("Nunca cole chave no chat nem em print. Ela fica só no aparelho e só sai "
            + "nas chamadas ao provedor que você configurou.", 13, false, Color.parseColor("#64748B")));

        content.addView(label("Cor do robô"));
        final Spinner colorS = new Spinner(this);
        ArrayAdapter<String> colorAdapter = new ArrayAdapter<String>(this,
            android.R.layout.simple_spinner_item, Bot.BOT_COLOR_NAMES_PT);
        colorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        colorS.setAdapter(colorAdapter);
        colorS.setSelection(Bot.colorIndexOf(base.color));
        content.addView(colorS);

        Button save = button(existing == null ? "Salvar robô" : "Salvar mudanças", new View.OnClickListener() {
            public void onClick(View v) {
                String name = nameF.getText().toString().trim();
                if (name.length() == 0) {
                    Toast.makeText(MainActivity.this, "Dê um nome ao robô.", Toast.LENGTH_LONG).show();
                    return;
                }
                Bot b = new Bot();
                b.id = base.id == null ? "" : base.id;
                b.name = name;
                b.job = jobF.getText().toString().trim();
                b.instructions = instF.getText().toString().trim();
                int pos = provS.getSelectedItemPosition();
                b.providerId = Bot.PRESET_IDS[pos < 0 ? 0 : pos];
                b.baseUrl = baseF.getText().toString().trim();
                b.modelId = modelF.getText().toString().trim();
                String typedKey = keyF.getText().toString().trim();
                b.apiKey = typedKey.length() > 0 ? typedKey : (base.apiKey == null ? "" : base.apiKey);
                int cp = colorS.getSelectedItemPosition();
                b.color = Bot.BOT_COLORS[cp < 0 ? 1 : cp];
                store.saveBot(b);
                Toast.makeText(MainActivity.this, "Robô salvo neste aparelho.", Toast.LENGTH_SHORT).show();
                showChat(b.id);
            }
        });
        content.addView(save);
        content.addView(button("Voltar para os robôs", new View.OnClickListener() {
            public void onClick(View v) { showBots(); }
        }));
    }

    private String missingConfig(Bot b) {
        StringBuilder sb = new StringBuilder();
        if (b.baseUrl == null || b.baseUrl.trim().length() == 0) sb.append("endereço do provedor");
        if (b.modelId == null || b.modelId.trim().length() == 0) {
            if (sb.length() > 0) sb.append(", ");
            sb.append("modelo");
        }
        if (!Bot.keyOptionalFor(b.providerId) && (b.apiKey == null || b.apiKey.trim().length() == 0)) {
            if (sb.length() > 0) sb.append(", ");
            sb.append("chave de API");
        }
        return sb.toString();
    }

    private void showChat(final String botId) {
        setNavActive(NAV_BOTS);
        content.removeAllViews();
        final Bot b = store.findBot(botId);
        if (b == null) { showBots(); return; }
        final String botName = b.name == null || b.name.length() == 0 ? "Robô" : b.name;

        content.addView(text(botName, 24, true, Color.parseColor("#111827")));
        if (b.job != null && b.job.trim().length() > 0)
            content.addView(text(b.job, 14, false, Color.parseColor("#475569")));
        String missing = missingConfig(b);
        if (missing.length() > 0) {
            content.addView(text("Falta configurar: " + missing + ". Um adulto precisa preencher em "
                + "Editar — sem isso o app não inventa resposta.", 14, false, Color.parseColor("#B45309")));
        } else {
            content.addView(text(presetLabel(b.providerId) + " · " + b.modelId
                + " — ligado ao provedor configurado neste aparelho.", 13, false, Color.parseColor("#64748B")));
        }

        final LinearLayout msgsBox = new LinearLayout(this);
        msgsBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(msgsBox);
        List<Store.Msg> hist = store.messages(botId);
        if (hist.isEmpty()) {
            msgsBox.addView(text("Sem mensagens ainda. Escreva abaixo — a mensagem fica guardada "
                + "só neste celular.", 14, false, Color.parseColor("#64748B")));
        }
        for (Store.Msg m : hist) appendBubble(msgsBox, b, m);

        final TextView status = text("", 14, false, Color.parseColor("#B91C1C"));
        content.addView(status);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        final EditText input = field("Escreva para " + botName + "...", "", false, false);
        row.addView(input, weightLp(3f));
        final Button sendBtn = button("Enviar", null);
        row.addView(sendBtn, weightLp(1f));
        content.addView(row);

        sendBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (sending) return;
                final String textIn = input.getText().toString().trim();
                if (textIn.length() == 0) {
                    Toast.makeText(MainActivity.this, "Escreva uma mensagem primeiro.", Toast.LENGTH_SHORT).show();
                    return;
                }
                final Store.Msg userMsg = new Store.Msg("user", textIn);
                store.addMessage(botId, userMsg);
                appendBubble(msgsBox, b, userMsg);
                input.setText("");
                scrollToBottom();
                sending = true;
                sendBtn.setEnabled(false);
                sendBtn.setText("Enviando...");
                status.setText("Enviando ao provedor configurado...");
                final Bot snap = store.findBot(botId);
                final List<Store.Msg> history = store.messages(botId);
                new Thread(new Runnable() {
                    public void run() {
                        try {
                            final String reply = ChatClient.chat(snap, history);
                            runOnUiThread(new Runnable() {
                                public void run() {
                                    Store.Msg am = new Store.Msg("assistant", reply);
                                    store.addMessage(botId, am);
                                    appendBubble(msgsBox, snap, am);
                                    status.setText("");
                                    scrollToBottom();
                                    sending = false;
                                    sendBtn.setEnabled(true);
                                    sendBtn.setText("Enviar");
                                }
                            });
                        } catch (final Exception e) {
                            runOnUiThread(new Runnable() {
                                public void run() {
                                    status.setText("Não respondeu: " + e.getMessage());
                                    sending = false;
                                    sendBtn.setEnabled(true);
                                    sendBtn.setText("Enviar");
                                }
                            });
                        }
                    }
                }).start();
            }
        });

        content.addView(button("Limpar conversa deste robô", new View.OnClickListener() {
            public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Limpar a conversa?")
                    .setMessage("Apaga as mensagens de “" + botName + "” guardadas neste celular.")
                    .setPositiveButton("Limpar", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) {
                            store.clearMessages(botId);
                            showChat(botId);
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            }
        }));
        content.addView(button("Editar robô", new View.OnClickListener() {
            public void onClick(View v) { showBotForm(botId); }
        }));
        content.addView(button("Voltar para os robôs", new View.OnClickListener() {
            public void onClick(View v) { showBots(); }
        }));
    }

    private void appendBubble(LinearLayout box, Bot b, Store.Msg m) {
        boolean mine = "user".equals(m.role);
        String who = mine ? "Você" : (b.name == null || b.name.length() == 0 ? "Robô" : b.name);
        TextView tv = text(who + "\n" + m.text, 15, false,
            mine ? Color.parseColor("#1E3A5F") : Color.parseColor("#111827"));
        tv.setPadding(dp(12), dp(10), dp(12), dp(10));
        int bg = mine ? Color.parseColor("#DBEAFE") : Color.parseColor("#FFFFFF");
        int stroke = mine ? Color.parseColor("#93C5FD") : Color.parseColor("#E2E8F0");
        tv.setBackground(cardBg(bg, stroke));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(8), 0, 0);
        tv.setLayoutParams(lp);
        box.addView(tv);
    }

    private void scrollToBottom() {
        scroll.post(new Runnable() {
            public void run() { scroll.fullScroll(View.FOCUS_DOWN); }
        });
    }

    private void showBrains() {
        setNavActive(NAV_BRAINS);
        content.removeAllViews();
        content.addView(text("Cérebros", 24, true, Color.parseColor("#111827")));
        content.addView(text("No AppuBot original, estes cérebros rodam no seu computador — ou num "
            + "computador AppuBot Cloud pareado — como agentes ACP, com a conta de um adulto logada lá. "
            + "Eles mexem nos apps e arquivos daquele computador. Nesta adaptação Android eles não rodam "
            + "dentro do celular, e nada disso é simulado aqui.", 14, false, Color.parseColor("#475569")));
        for (String[] brain : Bot.BUILTIN_BRAINS) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(cardBg(Color.WHITE, Color.parseColor("#E2E8F0")));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0, dp(12), 0, 0);
            card.setLayoutParams(clp);
            card.addView(text(brain[1], 17, true, Color.parseColor("#111827")));
            card.addView(text(brain[0], 12, false, Color.parseColor("#64748B")));
            card.addView(text(brainText(brain[0]), 14, false, Color.parseColor("#334155")));
            content.addView(card);
        }
        content.addView(sp(14));
        content.addView(text("Ligações diretas desta adaptação", 18, true, Color.parseColor("#111827")));
        content.addView(text("No formulário do robô dá para ligar o chat a um endereço compatível com "
            + "OpenAI (OpenCode Zen, OpenAI, DeepSeek, OpenRouter ou um endereço seu), digitando modelo "
            + "e chave só neste aparelho. Se o provedor recusar, o erro aparece na conversa.", 14, false, Color.parseColor("#475569")));
    }

    private String brainText(String id) {
        if ("claude-code".equals(id)) return "Agente no computador pareado, com a conta Claude de um adulto lá dentro.";
        if ("codex".equals(id)) return "Agente no computador pareado, com a conta ChatGPT/OpenAI de um adulto lá dentro.";
        if ("cursor".equals(id)) return "Agente no computador pareado, com a conta Cursor de um adulto lá dentro.";
        if ("grok".equals(id)) return "Agente no computador pareado, com a conta Grok/xAI de um adulto lá dentro.";
        if ("copilot".equals(id)) return "Agente no computador pareado, com a conta GitHub Copilot de um adulto lá dentro.";
        if ("opencode".equals(id)) return "No computador, pode usar modelos livres sem conta. Preferidos iniciais do upstream: "
            + Bot.FREE_MODELS_PREFERRED[0] + " e " + Bot.FREE_MODELS_PREFERRED[1]
            + ". Nesta adaptação, a ligação direta usa o endereço Zen configurado no robô — o provedor pode recusar sem chave ou conta válida; nada é prometido.";
        return "Agente no computador pareado.";
    }

    private void showComputer() {
        setNavActive(NAV_COMPUTER);
        content.removeAllViews();
        content.addView(text("Computador", 24, true, Color.parseColor("#111827")));
        content.addView(text("O AppuBot original é um time de robôs que roda no seu Mac, Windows ou Linux — "
            + "ou num computador AppuBot Cloud — e usa os apps e arquivos daquele computador. O app de celular "
            + "oficial do projeto está no repositório privado referenciado em .github/workflows/android.yml "
            + "(apps/mobile não está no repo público), então o pareamento completo não foi portado para esta "
            + "adaptação, e nenhum robô de desktop é fingido aqui dentro do celular.", 14, false, Color.parseColor("#475569")));
        content.addView(text("O que esta tela faz de verdade: guardar um endereço e testar se ele responde. "
            + "Responder não pareia nem conecta no AppuBot sozinho.", 14, false, Color.parseColor("#475569")));

        final EditText hostF = field("Ex.: 192.168.0.10 ou nome do computador na sua rede", store.computerHost(), false, false);
        content.addView(label("Endereço do computador"));
        content.addView(hostF);
        final EditText portF = field("Porta", store.computerPort(), false, false);
        portF.setInputType(InputType.TYPE_CLASS_NUMBER);
        content.addView(label("Porta"));
        content.addView(portF);

        final TextView status = text("", 14, false, Color.parseColor("#334155"));
        content.addView(status);

        content.addView(button("Salvar endereço neste aparelho", new View.OnClickListener() {
            public void onClick(View v) {
                store.saveComputer(hostF.getText().toString().trim(), portF.getText().toString().trim());
                Toast.makeText(MainActivity.this, "Endereço salvo neste aparelho.", Toast.LENGTH_SHORT).show();
            }
        }));
        content.addView(button("Testar se o endereço responde", new View.OnClickListener() {
            public void onClick(final View v) {
                final String host = hostF.getText().toString().trim();
                final String portStr = portF.getText().toString().trim();
                if (host.length() == 0 || portStr.length() == 0) {
                    status.setText("Preencha endereço e porta para testar.");
                    return;
                }
                final int port;
                try { port = Integer.parseInt(portStr); }
                catch (Exception e) { status.setText("Porta inválida: " + portStr); return; }
                if (port < 1 || port > 65535) { status.setText("Porta inválida: " + portStr); return; }
                v.setEnabled(false);
                status.setText("Testando " + host + ":" + port + "...");
                new Thread(new Runnable() {
                    public void run() {
                        try {
                            final String r = ChatClient.testReach(host, port);
                            runOnUiThread(new Runnable() {
                                public void run() { status.setText(r); v.setEnabled(true); }
                            });
                        } catch (final Exception e) {
                            runOnUiThread(new Runnable() {
                                public void run() {
                                    status.setText("Não respondeu: " + e.getMessage());
                                    v.setEnabled(true);
                                }
                            });
                        }
                    }
                }).start();
            }
        }));
    }

    private void showAbout() {
        setNavActive(NAV_ABOUT);
        content.removeAllViews();
        content.addView(text("Sobre o Aris", 24, true, Color.parseColor("#111827")));
        String body =
            "Aris é uma adaptação Android feita a partir do AppuBot, o time de robôs de IA do projeto "
            + "sarthakguptadev/AppuBot no GitHub.\n\n"
            + "Baseado no AppuBot de Sarthak Gupta (sarthakguptadev/AppuBot), sob a Apache License 2.0. "
            + "LICENSE e NOTICE ficam intactos na fonte desta entrega, com o crédito ao projeto original.\n\n"
            + "O que esta adaptação faz de verdade: criar robôs (nome, trabalho, instruções, provedor, "
            + "modelo e cor, nos campos do Bot original); guardar robôs e conversas só neste celular; e "
            + "conversar com o provedor que um adulto configurar aqui no aparelho. Sem provedor configurado, "
            + "o app diz o que falta em vez de inventar resposta.\n\n"
            + "O que ficou de fora: os robôs rodando no computador (clicar e digitar em apps, arquivos locais, "
            + "agentes Claude Code, Codex, Cursor, Grok, Copilot e OpenCode instalados e logados lá, e o "
            + "AppuBot Cloud pareado). Isso exige o computador pareado de verdade; não foi simulado no celular.\n\n"
            + "Grátis de verdade: software aberto, sem paywall embutido e sem nenhuma chave, conta ou crédito "
            + "embutido. Isto não promete IA ilimitada nem grátis: quem responde é o provedor configurado, com "
            + "a conta ou a chave de um adulto, digitada só neste aparelho.\n\n"
            + "Ícone: o ícone do Aris foi criado para esta adaptação. A marca e o robô do AppuBot original "
            + "não foram reaproveitados (ficam fora do alcance da Apache — ver NOTICE no projeto original).\n\n"
            + "Teste neste aparelho: instalar e abrir no Galaxy A32, com um adulto por perto, ainda está "
            + "pendente. A validação feita foi fora do aparelho (empacotamento, assinatura e estrutura do APK).";
        content.addView(text(body, 15, false, Color.parseColor("#1F2937")));

        String versionLine = "Versão do Aris: 1.0.0";
        try {
            String vn = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            if (vn != null && vn.length() > 0) versionLine = "Versão do Aris: " + vn;
        } catch (Exception ignored) { }
        content.addView(sp(12));
        content.addView(text(versionLine, 14, true, Color.parseColor("#111827")));

        String nativeLine;
        try {
            int nv = nativeVersion();
            nativeLine = "Biblioteca nativa arm64 do Aris: versão " + nv + ".";
        } catch (Throwable t) {
            nativeLine = "Biblioteca nativa arm64 do Aris não carregou neste aparelho (o resto do app continua funcionando em Java).";
        }
        content.addView(text(nativeLine, 14, false, Color.parseColor("#475569")));
    }

    private String presetLabel(String providerId) {
        int i = Bot.presetIndexOf(providerId);
        if (i >= 0) return Bot.PRESET_LABELS[i];
        return providerId == null || providerId.length() == 0 ? "Provedor" : providerId;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String s, int sp, boolean bold, int color) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        tv.setPadding(0, dp(4), 0, dp(4));
        return tv;
    }

    private TextView label(String s) {
        TextView tv = text(s, 14, true, Color.parseColor("#334155"));
        tv.setPadding(0, dp(12), 0, dp(2));
        return tv;
    }

    private View sp(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(h)));
        return v;
    }

    private Button button(String s, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(15);
        b.setAllCaps(false);
        if (listener != null) b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(8), 0, 0);
        b.setLayoutParams(lp);
        return b;
    }

    private LinearLayout.LayoutParams weightLp() { return weightLp(1f); }

    private LinearLayout.LayoutParams weightLp(float w) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
        lp.setMargins(dp(3), dp(8), dp(3), 0);
        lp.gravity = Gravity.CENTER_VERTICAL;
        return lp;
    }

    private EditText field(String hint, String value, boolean multiline, boolean password) {
        EditText e = new EditText(this);
        e.setHint(hint);
        if (value != null && value.length() > 0) e.setText(value);
        e.setTextSize(16);
        e.setPadding(dp(10), dp(10), dp(10), dp(10));
        e.setBackground(cardBg(Color.WHITE, Color.parseColor("#CBD5E1")));
        e.setMinLines(multiline ? 3 : 1);
        if (multiline) e.setGravity(Gravity.TOP | Gravity.START);
        if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, 0);
        e.setLayoutParams(lp);
        return e;
    }

    private GradientDrawable cardBg(int fill, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(12));
        g.setColor(fill);
        g.setStroke(dp(1), stroke);
        return g;
    }
}
