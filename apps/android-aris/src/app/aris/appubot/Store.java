package app.aris.appubot;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Guardado local do Aris: robos, conversas e computador, so neste aparelho. */
public class Store {
    private final SharedPreferences prefs;

    public static class Msg {
        public String role = "user";
        public String text = "";
        public long ts = 0;
        public Msg() {}
        public Msg(String r, String t) { role = r; text = t; ts = System.currentTimeMillis(); }
    }

    public Store(Context ctx) {
        prefs = ctx.getSharedPreferences("aris_store", Context.MODE_PRIVATE);
    }

    public List<Bot> listBots() {
        List<Bot> out = new ArrayList<Bot>();
        String raw = prefs.getString("bots_json", "[]");
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null) continue;
                Bot b = new Bot();
                b.id = o.optString("id", "");
                b.name = o.optString("name", "Robo");
                b.job = o.optString("job", "");
                b.instructions = o.optString("instructions", "");
                b.providerId = o.optString("providerId", "opencode");
                b.modelId = o.optString("modelId", "");
                b.baseUrl = o.optString("baseUrl", "");
                b.apiKey = o.optString("apiKey", "");
                b.color = o.optString("color", "#F28327");
                if (b.id.length() > 0) out.add(b);
            }
        } catch (Exception ignored) { }
        return out;
    }

    public Bot findBot(String id) {
        for (Bot b : listBots()) if (b.id.equals(id)) return b;
        return null;
    }

    public void saveBot(Bot b) {
        if (b.id == null || b.id.length() == 0) b.id = UUID.randomUUID().toString();
        List<Bot> all = listBots();
        boolean replaced = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).id.equals(b.id)) { all.set(i, b); replaced = true; break; }
        }
        if (!replaced) all.add(b);
        writeBots(all);
    }

    public void deleteBot(String id) {
        List<Bot> all = listBots();
        List<Bot> kept = new ArrayList<Bot>();
        for (Bot b : all) if (!b.id.equals(id)) kept.add(b);
        writeBots(kept);
        JSONObject m = allMessagesObject();
        m.remove(id);
        prefs.edit().putString("messages_json", m.toString()).apply();
    }

    private void writeBots(List<Bot> all) {
        JSONArray a = new JSONArray();
        for (Bot b : all) {
            JSONObject o = new JSONObject();
            try {
                o.put("id", b.id); o.put("name", b.name); o.put("job", b.job);
                o.put("instructions", b.instructions); o.put("providerId", b.providerId);
                o.put("modelId", b.modelId); o.put("baseUrl", b.baseUrl);
                o.put("apiKey", b.apiKey); o.put("color", b.color);
                a.put(o);
            } catch (Exception ignored) { }
        }
        prefs.edit().putString("bots_json", a.toString()).apply();
    }

    private JSONObject allMessagesObject() {
        try { return new JSONObject(prefs.getString("messages_json", "{}")); }
        catch (Exception e) { return new JSONObject(); }
    }

    public List<Msg> messages(String botId) {
        List<Msg> out = new ArrayList<Msg>();
        JSONObject all = allMessagesObject();
        JSONArray a = all.optJSONArray(botId);
        if (a == null) return out;
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            Msg m = new Msg();
            m.role = o.optString("role", "user");
            m.text = o.optString("text", "");
            m.ts = o.optLong("ts", 0);
            out.add(m);
        }
        return out;
    }

    public void addMessage(String botId, Msg m) {
        JSONObject all = allMessagesObject();
        JSONArray a = all.optJSONArray(botId);
        if (a == null) { a = new JSONArray(); }
        JSONObject o = new JSONObject();
        try { o.put("role", m.role); o.put("text", m.text); o.put("ts", m.ts); a.put(o); all.put(botId, a); }
        catch (Exception ignored) { }
        prefs.edit().putString("messages_json", all.toString()).apply();
    }

    public void clearMessages(String botId) {
        JSONObject all = allMessagesObject();
        all.remove(botId);
        prefs.edit().putString("messages_json", all.toString()).apply();
    }

    public String computerHost() { return prefs.getString("computer_host", ""); }
    public String computerPort() { return prefs.getString("computer_port", ""); }
    public void saveComputer(String host, String port) {
        prefs.edit().putString("computer_host", host).putString("computer_port", port).apply();
    }
}
