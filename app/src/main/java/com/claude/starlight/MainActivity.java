package com.claude.starlight;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;

public class MainActivity extends Activity {

    private static final String PREFS = "starlight";
    private static final String KEY_SKY = "sky";

    private SkyView sky;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sky = new SkyView(this);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        sky.load(prefs.getString(KEY_SKY, ""));
        setContentView(sky);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // save the sky so your constellations are still here next time
        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putString(KEY_SKY, sky.serialize())
                .apply();
    }
}
