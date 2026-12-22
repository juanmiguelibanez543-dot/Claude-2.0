package com.claude.starlight;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

/**
 * A night sky you can draw on.
 * Tap to place a star. Drag to leave a trail of stars joined into a constellation.
 */
public class SkyView extends View {

    private static final int[] PALETTE = {
            0xFFFFF2C6, // warm
            0xFFBFD9FF, // cool
            0xFFFFD6E8, // rose
            0xFFFFFFFF  // white
    };
    private static final int WHITE_INDEX = 3;
    private static final int MAX_CONSTELLATIONS = 60;
    private static final float STREAK_LIFE = 0.9f; // seconds a shooting star lasts

    private static class Star {
        float nx, ny;   // position as a fraction of the screen (0..1), so it survives rotation
        float sizeDp;
        float phase;    // makes each star twinkle out of step with the others
        int colorIndex;
    }

    private static class Streak {
        float x0, y0, vx, vy;
        long born;
    }

    private final ArrayList<ArrayList<Star>> constellations = new ArrayList<>();
    private final ArrayList<Star> backdrop = new ArrayList<>();
    private final ArrayList<Streak> streaks = new ArrayList<>();
    private final Random rng = new Random();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bgPaint = new Paint();
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF undoBtn = new RectF();
    private final RectF clearBtn = new RectF();
    private final float density;

    private ArrayList<Star> current; // the constellation being drawn right now
    private boolean ignoreTouch;     // true when a touch started on a button
    private float lastX, lastY;
    private long nextStreakAt;

    public SkyView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(14 * density);
        labelPaint.setTextAlign(Paint.Align.LEFT);
        labelPaint.setTextSize(14 * density);

        // Faint background stars. Seeded so the sky looks the same every launch.
        Random seeded = new Random(42);
        for (int i = 0; i < 90; i++) {
            Star s = new Star();
            s.nx = seeded.nextFloat();
            s.ny = seeded.nextFloat();
            s.sizeDp = 0.5f + seeded.nextFloat() * 0.9f;
            s.phase = seeded.nextFloat() * 6.2832f;
            s.colorIndex = WHITE_INDEX;
            backdrop.add(s);
        }
        nextStreakAt = SystemClock.uptimeMillis() + 3000;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        bgPaint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{0xFF050816, 0xFF0B1026, 0xFF241B4B},
                new float[]{0f, 0.6f, 1f},
                Shader.TileMode.CLAMP));

        float margin = 16 * density;
        float bw = 92 * density;
        float bh = 40 * density;
        float bottom = h - 48 * density; // sits above the gesture bar
        clearBtn.set(w - margin - bw, bottom - bh, w - margin, bottom);
        undoBtn.set(clearBtn.left - 8 * density - bw, bottom - bh,
                clearBtn.left - 8 * density, bottom);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        long now = SystemClock.uptimeMillis();
        float t = now / 1000f;

        canvas.drawRect(0, 0, w, h, bgPaint);

        // distant stars
        paint.setStyle(Paint.Style.FILL);
        for (Star s : backdrop) {
            float tw = 0.5f + 0.5f * (float) Math.sin(t * 1.5f + s.phase);
            paint.setColor(PALETTE[s.colorIndex]);
            paint.setAlpha((int) (60 + 120 * tw));
            canvas.drawCircle(s.nx * w, s.ny * h, s.sizeDp * density, paint);
        }

        // lines joining each constellation
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f * density);
        paint.setColor(0xFFFFFFFF);
        paint.setAlpha(90);
        for (ArrayList<Star> c : constellations) {
            for (int i = 1; i < c.size(); i++) {
                Star a = c.get(i - 1);
                Star b = c.get(i);
                canvas.drawLine(a.nx * w, a.ny * h, b.nx * w, b.ny * h, paint);
            }
        }

        // the stars themselves, each with a soft glow
        paint.setStyle(Paint.Style.FILL);
        for (ArrayList<Star> c : constellations) {
            for (Star s : c) {
                float tw = 0.65f + 0.35f * (float) Math.sin(t * 2f + s.phase);
                float r = s.sizeDp * density * (0.85f + 0.15f * tw);
                float x = s.nx * w;
                float y = s.ny * h;
                paint.setColor(PALETTE[s.colorIndex]);
                paint.setAlpha((int) (50 * tw));
                canvas.drawCircle(x, y, r * 3.4f, paint);
                paint.setAlpha((int) (110 * tw));
                canvas.drawCircle(x, y, r * 1.8f, paint);
                paint.setAlpha(255);
                canvas.drawCircle(x, y, r, paint);
            }
        }

        drawStreaks(canvas, now, w, h);

        if (constellations.isEmpty()) {
            textPaint.setColor(0xFFFFFFFF);
            textPaint.setAlpha((int) (110 + 60 * Math.sin(t * 2)));
            canvas.drawText("Tap or drag to make stars", w / 2f, h / 2f, textPaint);
        }

        drawButton(canvas, undoBtn, "Undo");
        drawButton(canvas, clearBtn, "Clear");

        labelPaint.setColor(0xFFFFFFFF);
        labelPaint.setAlpha(150);
        canvas.drawText("Stars: " + countStars(), 16 * density, 40 * density, labelPaint);

        postInvalidateOnAnimation(); // keep the sky twinkling
    }

    private void drawStreaks(Canvas canvas, long now, int w, int h) {
        if (now >= nextStreakAt) {
            Streak s = new Streak();
            s.x0 = rng.nextFloat() * w * 0.6f;
            s.y0 = rng.nextFloat() * h * 0.3f;
            s.vx = w * (0.8f + rng.nextFloat() * 0.5f);
            s.vy = h * (0.25f + rng.nextFloat() * 0.2f);
            s.born = now;
            streaks.add(s);
            nextStreakAt = now + 6000 + rng.nextInt(7000);
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(2.5f * density);
        for (int i = streaks.size() - 1; i >= 0; i--) {
            Streak s = streaks.get(i);
            float age = (now - s.born) / 1000f;
            if (age >= STREAK_LIFE) {
                streaks.remove(i);
                continue;
            }
            float px = s.x0 + s.vx * age;
            float py = s.y0 + s.vy * age;
            paint.setColor(0xFFFFFFFF);
            paint.setAlpha((int) (230 * (1f - age / STREAK_LIFE)));
            canvas.drawLine(px - s.vx * 0.2f, py - s.vy * 0.2f, px, py, paint);
        }
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    private void drawButton(Canvas canvas, RectF r, String label) {
        float radius = 12 * density;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
        paint.setAlpha(28);
        canvas.drawRoundRect(r, radius, radius, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f * density);
        paint.setAlpha(110);
        canvas.drawRoundRect(r, radius, radius, paint);

        textPaint.setColor(0xFFFFFFFF);
        textPaint.setAlpha(220);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        canvas.drawText(label, r.centerX(), r.centerY() - (fm.ascent + fm.descent) / 2f, textPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX();
        float y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (undoBtn.contains(x, y)) {
                    undo();
                    ignoreTouch = true;
                    return true;
                }
                if (clearBtn.contains(x, y)) {
                    clearAll();
                    ignoreTouch = true;
                    return true;
                }
                ignoreTouch = false;
                current = new ArrayList<>();
                constellations.add(current);
                trimOld();
                addStar(x, y);
                return true;

            case MotionEvent.ACTION_MOVE:
                if (!ignoreTouch && current != null) {
                    float dx = x - lastX;
                    float dy = y - lastY;
                    float gap = 56 * density; // distance between stars along a drag
                    if (dx * dx + dy * dy > gap * gap) {
                        addStar(x, y);
                    }
                }
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                current = null;
                ignoreTouch = false;
                return true;

            default:
                return true;
        }
    }

    private void addStar(float x, float y) {
        Star s = new Star();
        s.nx = x / getWidth();
        s.ny = y / getHeight();
        s.sizeDp = 2f + rng.nextFloat() * 3f;
        s.phase = rng.nextFloat() * 6.2832f;
        s.colorIndex = rng.nextInt(PALETTE.length);
        current.add(s);
        lastX = x;
        lastY = y;
    }

    private void trimOld() {
        while (constellations.size() > MAX_CONSTELLATIONS) {
            constellations.remove(0); // forget the oldest so the sky stays smooth
        }
    }

    private void undo() {
        if (!constellations.isEmpty()) {
            constellations.remove(constellations.size() - 1);
        }
    }

    private void clearAll() {
        constellations.clear();
        current = null;
    }

    private int countStars() {
        int total = 0;
        for (ArrayList<Star> c : constellations) {
            total += c.size();
        }
        return total;
    }

    /** Turns the sky into text so it can be saved: stars split by |, constellations by ; */
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (ArrayList<Star> c : constellations) {
            if (c.isEmpty()) continue;
            if (sb.length() > 0) sb.append(';');
            for (int i = 0; i < c.size(); i++) {
                Star s = c.get(i);
                if (i > 0) sb.append('|');
                sb.append(s.nx).append(',')
                        .append(s.ny).append(',')
                        .append(s.sizeDp).append(',')
                        .append(s.phase).append(',')
                        .append(s.colorIndex);
            }
        }
        return sb.toString();
    }

    /** Restores a sky saved by serialize(). Anything unreadable is skipped. */
    public void load(String data) {
        constellations.clear();
        if (data == null || data.isEmpty()) return;
        for (String group : data.split(";")) {
            ArrayList<Star> c = new ArrayList<>();
            for (String item : group.split("\\|")) {
                String[] p = item.split(",");
                if (p.length != 5) continue;
                try {
                    Star s = new Star();
                    s.nx = Float.parseFloat(p[0]);
                    s.ny = Float.parseFloat(p[1]);
                    s.sizeDp = Float.parseFloat(p[2]);
                    s.phase = Float.parseFloat(p[3]);
                    s.colorIndex = Math.max(0,
                            Math.min(PALETTE.length - 1, Integer.parseInt(p[4])));
                    c.add(s);
                } catch (NumberFormatException ignored) {
                    // skip a damaged star
                }
            }
            if (!c.isEmpty()) constellations.add(c);
        }
    }
}
