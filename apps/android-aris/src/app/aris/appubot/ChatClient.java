package app.aris.appubot;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URL;
import java.util.List;

/**
 * Ligação direta desta adaptação: uma chamada real de chat completions ao
 * endereço compatível com OpenAI que um adulto configurou neste aparelho.
 * Sem endereço/modelo/chave (quando exigida) nenhuma chamada é feita e o
 * erro é dito na tela. Nada aqui inventa uma resposta.
 */
public class ChatClient {

    public static String chat(Bot bot, List<Store.Msg> history) throws Exception {
        String base = bot.baseUrl == null ? "" : bot.baseUrl.trim();
        while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        if (base.length() == 0) throw new Exception("Falta o endereço do provedor no robô (editar robô).");
        if (bot.modelId == null || bot.modelId.trim().length() == 0)
            throw new Exception("Falta o modelo no robô (editar robô).");
        boolean keyOptional = Bot.keyOptionalFor(bot.providerId);
        if (!keyOptional && (bot.apiKey == null || bot.apiKey.trim().length() == 0))
            throw new Exception("Falta a chave de API neste aparelho. Um adulto precisa digitar a chave no robô; nenhuma chave vem embutida no app.");

        JSONObject body = new JSONObject();
        body.put("model", bot.modelId.trim());
        JSONArray msgs = new JSONArray();
        String system = "";
        if (bot.job != null && bot.job.trim().length() > 0) system += "Trabalho do robô: " + bot.job.trim() + "\n";
        if (bot.instructions != null && bot.instructions.trim().length() > 0) system += bot.instructions.trim();
        if (system.trim().length() > 0) {
            JSONObject s = new JSONObject(); s.put("role", "system"); s.put("content", system.trim()); msgs.put(s);
        }
        for (Store.Msg m : history) {
            JSONObject o = new JSONObject();
            o.put("role", m.role); o.put("content", m.text); msgs.put(o);
        }
        body.put("messages", msgs);
        body.put("temperature", 0.7);

        HttpURLConnection c = (HttpURLConnection) new URL(base + "/chat/completions").openConnection();
        c.setConnectTimeout(30000); c.setReadTimeout(60000);
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json");
        if (bot.apiKey != null && bot.apiKey.trim().length() > 0)
            c.setRequestProperty("Authorization", "Bearer " + bot.apiKey.trim());
        c.setDoOutput(true);
        OutputStream out = c.getOutputStream();
        out.write(body.toString().getBytes("UTF-8"));
        out.close();

        int code = c.getResponseCode();
        InputStream in = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
        String resp = readAll(in);
        if (code < 200 || code >= 300) {
            String detail = resp;
            try {
                JSONObject e = new JSONObject(resp);
                JSONObject err = e.optJSONObject("error");
                if (err != null) detail = err.optString("message", resp);
            } catch (Exception ignored) { }
            throw new Exception("O provedor respondeu HTTP " + code + ": " + truncate(detail, 400));
        }
        JSONObject r = new JSONObject(resp);
        JSONArray choices = r.optJSONArray("choices");
        if (choices == null || choices.length() == 0)
            throw new Exception("O provedor respondeu sem escolhas (choices): " + truncate(resp, 300));
        JSONObject first = choices.optJSONObject(0);
        JSONObject message = first == null ? null : first.optJSONObject("message");
        String content = message == null ? "" : message.optString("content", "");
        if (content == null || content.trim().length() == 0)
            throw new Exception("A resposta do provedor veio vazia.");
        return content.trim();
    }

    /** Teste real de alcance: abre um socket TCP ao endereço/porta e mede o tempo. Não pareia nem conecta no gateway. */
    public static String testReach(String host, int port) throws Exception {
        long t0 = System.currentTimeMillis();
        InetAddress addr = InetAddress.getByName(host);
        Socket s = new Socket();
        try {
            s.connect(new java.net.InetSocketAddress(addr, port), 5000);
            long ms = System.currentTimeMillis() - t0;
            return "O endereço " + host + ":" + port + " respondeu em " + ms + " ms.";
        } finally {
            try { s.close(); } catch (Exception ignored) { }
        }
    }

    private static String readAll(InputStream in) throws Exception {
        if (in == null) return "";
        BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[4096];
        int n;
        while ((n = r.read(buf)) > 0) sb.append(buf, 0, n);
        r.close();
        return sb.toString();
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        String t = s.replace('\n', ' ').trim();
        return t.length() > max ? t.substring(0, max) + "..." : t;
    }
}
