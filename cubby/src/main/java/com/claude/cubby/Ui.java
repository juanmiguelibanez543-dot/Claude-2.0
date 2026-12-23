package com.claude.cubby;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Colors and small helpers for building screens in code (no XML layouts needed). */
final class Ui {

    static final int BG = 0xF2191920;        // floating panel (a little see-through)
    static final int SOLID_BG = 0xFF17171B;  // app background
    static final int CARD = 0xFF25252C;
    static final int CARD_LIGHT = 0xFF383842;
    static final int GREEN = 0xFF5DA130;
    static final int GREEN_DARK = 0xFF3F7A22;
    static final int GOLD = 0xFFFFC843;
    static final int RED = 0xFFC8433A;
    static final int TEXT = 0xFFF2F2F2;
    static final int MUTED = 0xFFA9A9B3;

    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Ui() { }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable box(Context c, int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    static GradientDrawable oval(Context c, int fill, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fill);
        d.setStroke(dp(c, 2), stroke);
        return d;
    }

    static TextView text(Context c, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    /** A normal button (a TextView, so it looks the same everywhere). */
    static TextView button(Context c, String label, int bg, int fg) {
        TextView b = text(c, label, 13, fg, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(box(c, bg, 8));
        b.setPadding(dp(c, 8), dp(c, 6), dp(c, 8), dp(c, 6));
        b.setClickable(true);
        return b;
    }

    /** A small tab-like button for tight spaces. Use styleToggle to show it as selected. */
    static TextView chip(Context c, String label) {
        TextView t = text(c, label, 12, TEXT, true);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setBackground(box(c, CARD_LIGHT, 8));
        t.setPadding(dp(c, 3), dp(c, 7), dp(c, 3), dp(c, 7));
        t.setClickable(true);
        return t;
    }

    static void styleToggle(TextView t, boolean on) {
        Context c = t.getContext();
        int l = t.getPaddingLeft();
        int top = t.getPaddingTop();
        int r = t.getPaddingRight();
        int b = t.getPaddingBottom();
        t.setBackground(box(c, on ? GREEN : CARD_LIGHT, 8));
        t.setTextColor(on ? 0xFFFFFFFF : TEXT);
        t.setPadding(l, top, r, b);
    }

    static LinearLayout row(Context c) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    static LinearLayout column(Context c) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        return col;
    }

    static LinearLayout card(Context c) {
        LinearLayout col = column(c);
        col.setBackground(box(c, CARD, 12));
        int p = dp(c, 12);
        col.setPadding(p, p, p, p);
        return col;
    }

    /** Layout params: width/height in pixels (or MATCH/WRAP), margins in dp. */
    static LinearLayout.LayoutParams lp(Context c, int w, int h, float weight,
                                        float left, float top, float right, float bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, weight);
        p.setMargins(dp(c, left), dp(c, top), dp(c, right), dp(c, bottom));
        return p;
    }
}
