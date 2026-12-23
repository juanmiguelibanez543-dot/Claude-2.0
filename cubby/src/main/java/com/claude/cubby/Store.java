package com.claude.cubby;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Everything Cubby remembers, kept in the app's private storage. */
final class Store {

    static final int MAX_SPOTS = 100;

    private static final String PREFS = "cubby";
    private static final String KEY_SPOTS = "spots";
    private static final String KEY_ME = "me";
    private static final String KEY_NOTES = "notes";
    private static final String KEY_DAY = "daySync";

    private Store() { }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ----- spots -----

    static synchronized List<Spot> getSpots(Context c) {
        List<Spot> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(c).getString(KEY_SPOTS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) out.add(fromJson(o));
            }
        } catch (JSONException ignored) {
            // damaged data: start with an empty list
        }
        return out;
    }

    static synchronized boolean addSpot(Context c, Spot spot) {
        List<Spot> all = getSpots(c);
        if (all.size() >= MAX_SPOTS) return false;
        all.add(spot);
        saveSpots(c, all);
        return true;
    }

    static synchronized void removeSpot(Context c, int index) {
        List<Spot> all = getSpots(c);
        if (index < 0 || index >= all.size()) return;
        all.remove(index);
        saveSpots(c, all);
    }

    private static void saveSpots(Context c, List<Spot> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Spot s : list) arr.put(toJson(s));
        } catch (JSONException ignored) {
            return;
        }
        prefs(c).edit().putString(KEY_SPOTS, arr.toString()).apply();
    }

    private static JSONObject toJson(Spot s) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("n", s.name);
        o.put("d", s.dim);
        o.put("x", s.x);
        o.put("y", s.y);
        o.put("z", s.z);
        return o;
    }

    private static Spot fromJson(JSONObject o) {
        return new Spot(o.optString("n", "Spot"), o.optInt("d", 0),
                o.optInt("x", 0), o.optInt("y", 64), o.optInt("z", 0));
    }

    // ----- where the player is -----

    static Spot getMe(Context c) {
        String raw = prefs(c).getString(KEY_ME, null);
        if (raw == null) return null;
        try {
            return fromJson(new JSONObject(raw));
        } catch (JSONException e) {
            return null;
        }
    }

    static void setMe(Context c, Spot me) {
        try {
            prefs(c).edit().putString(KEY_ME, toJson(me).toString()).apply();
        } catch (JSONException ignored) {
            // nothing to save
        }
    }

    // ----- notes -----

    static String getNotes(Context c) {
        return prefs(c).getString(KEY_NOTES, "");
    }

    static void setNotes(Context c, String notes) {
        prefs(c).edit().putString(KEY_NOTES, notes).apply();
    }

    // ----- day clock: the moment (in real time) that the Minecraft day started -----

    static long getDaySync(Context c) {
        return prefs(c).getLong(KEY_DAY, 0L);
    }

    static void setDaySync(Context c, long millis) {
        prefs(c).edit().putLong(KEY_DAY, millis).apply();
    }
}
