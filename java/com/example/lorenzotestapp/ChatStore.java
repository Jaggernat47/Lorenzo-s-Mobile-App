package com.example.lorenzotestapp;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps a copy of each chat on the phone, so the home list and old chats show up
 * instantly (and even before the server answers). The server is the real source.
 */
public class ChatStore {

    private static final String PREFS = "chat_store";
    private static final String CONVERSATIONS = "conversations";

    public static class Entry {
        public final boolean mine;
        public final String sender;
        public final String text;
        public final String time;

        public Entry(boolean mine, String sender, String text, String time) {
            this.mine = mine;
            this.sender = sender;
            this.text = text;
            this.time = time;
        }
    }

    public static class Conversation {
        public final String key;
        public final String name;
        public final Entry last;

        Conversation(String key, String name, Entry last) {
            this.key = key;
            this.name = name;
            this.last = last;
        }
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Saved messages with one classmate, oldest first. */
    public static List<Entry> load(Context c, String key) {
        List<Entry> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(c).getString("chat_" + key, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String sender = o.getString("sender");
                boolean mine = o.optBoolean("mine", sender.equals(Session.MY_NAME));
                list.add(new Entry(mine, sender, o.getString("text"), o.optString("time", "")));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    /** Replaces the saved chat with the latest messages from the server. */
    public static void save(Context c, String key, String contactName, List<Entry> entries) {
        if (entries.isEmpty()) return;
        try {
            SharedPreferences p = prefs(c);
            int previousCount = load(c, key).size();

            JSONArray chat = new JSONArray();
            for (Entry e : entries) {
                JSONObject o = new JSONObject();
                o.put("mine", e.mine);
                o.put("sender", e.sender);
                o.put("text", e.text);
                o.put("time", e.time);
                chat.put(o);
            }

            // Conversation list: new or updated chats go to the top
            JSONArray old = new JSONArray(p.getString(CONVERSATIONS, "[]"));
            boolean exists = false;
            for (int i = 0; i < old.length(); i++) {
                if (old.getJSONObject(i).getString("key").equals(key)) exists = true;
            }
            JSONArray fresh = new JSONArray();
            if (!exists || entries.size() != previousCount) {
                JSONObject me = new JSONObject();
                me.put("key", key);
                me.put("name", contactName);
                fresh.put(me);
                for (int i = 0; i < old.length(); i++) {
                    JSONObject o = old.getJSONObject(i);
                    if (!o.getString("key").equals(key)) fresh.put(o);
                }
            } else {
                fresh = old;
            }

            p.edit()
                    .putString("chat_" + key, chat.toString())
                    .putString(CONVERSATIONS, fresh.toString())
                    .apply();
        } catch (JSONException ignored) {
        }
    }

    /** Everyone you have chatted with, most recent first. */
    public static List<Conversation> conversations(Context c) {
        List<Conversation> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(c).getString(CONVERSATIONS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String key = o.getString("key");
                List<Entry> chat = load(c, key);
                Entry last = chat.isEmpty() ? null : chat.get(chat.size() - 1);
                list.add(new Conversation(key, o.getString("name"), last));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }
}
