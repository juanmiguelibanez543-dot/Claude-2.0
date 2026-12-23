package com.claude.cubby;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * A number pad drawn on screen. The floating panel can't open the phone keyboard
 * (that would steal focus from Minecraft), so it types numbers with this instead.
 */
final class NumPad {

    interface KeyListener {
        void onKey(String key);
    }

    /** A number being typed, such as -120. */
    static final class Field {
        String text = "";

        void apply(String key) {
            if ("<".equals(key)) {
                if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
            } else if ("-".equals(key)) {
                text = text.startsWith("-") ? text.substring(1) : "-" + text;
            } else if (text.length() < 8) {
                if (text.equals("0")) text = key;
                else if (text.equals("-0")) text = "-" + key;
                else text = text + key;
            }
        }

        boolean hasValue() {
            return !text.isEmpty() && !text.equals("-");
        }

        int value() {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        String show() {
            return text.isEmpty() ? "-" : text;
        }
    }

    private NumPad() { }

    static View build(Context c, final KeyListener listener) {
        String[][] labels = {
                {"7", "8", "9"},
                {"4", "5", "6"},
                {"1", "2", "3"},
                {"+/-", "0", "DEL"}
        };
        String[][] keys = {
                {"7", "8", "9"},
                {"4", "5", "6"},
                {"1", "2", "3"},
                {"-", "0", "<"}
        };
        LinearLayout pad = Ui.column(c);
        for (int r = 0; r < labels.length; r++) {
            LinearLayout row = Ui.row(c);
            for (int k = 0; k < labels[r].length; k++) {
                final String key = keys[r][k];
                TextView b = Ui.button(c, labels[r][k], Ui.CARD_LIGHT, Ui.TEXT);
                b.setTextSize(14);
                b.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        listener.onKey(key);
                    }
                });
                row.addView(b, Ui.lp(c, 0, Ui.dp(c, 34), 1f, 2, 2, 2, 2));
            }
            pad.addView(row);
        }
        return pad;
    }
}
