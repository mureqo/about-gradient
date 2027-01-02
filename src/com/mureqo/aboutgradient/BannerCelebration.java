package com.mureqo.aboutgradient;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

final class BannerCelebration {
    private static final int[] LIGHT = {0xffb52b43, 0xffc35c00, 0xff7443af, 0xff245bc0, 0xff00866b};
    private static final int[] DARK = {0xffff8090, 0xffffb950, 0xffbc9bff, 0xff75b6ff, 0xff56d9b2};
    private static final float[] X = {.28f, .69f, .50f}, Y = {.50f, .37f, .30f};
    private static final float[] DELAY = {0f, .12f, .25f};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final float radius, density;
    private final int[] colors;

    BannerCelebration(float radius, float density, boolean dark) {
        this.radius = radius;
        this.density = density;
        colors = dark ? DARK : LIGHT;
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    void draw(Canvas canvas, int width, int height, float progress) {
        float time = CelebrationTiming.particleTime(progress);
        if (time < 0f || width <= 0 || height <= 0) return;
        int saved = canvas.save();
        clip.reset();
        clip.addRoundRect(0, 0, width, height, radius, radius, Path.Direction.CW);
        canvas.clipPath(clip);
        float extent = Math.min(width, height);
        for (int burst = 0; burst < X.length; burst++) {
            float t = (time - DELAY[burst]) / (1f - DELAY[burst]);
            if (t <= 0f || t >= 1f) continue;
            float travel = 1f - (1f - t) * (1f - t);
            float tail = Math.max(0f, travel - .10f * (1f - t));
            float alpha = Math.min(1f, t / .09f) * (1f - CelebrationTiming.smooth(t));
            for (int i = 0; i < 16; i++) {
                double angle = 2 * Math.PI * i / 16 + burst * .47;
                float dx = (float) Math.cos(angle), dy = (float) Math.sin(angle);
                float distance = extent * (.16f + .065f * (i % 3));
                float cx = width * X[burst], cy = height * Y[burst];
                float drop = extent * .15f * t * t;
                float x = cx + dx * distance * travel, y = cy + dy * distance * travel + drop;
                paint.setColor(colors[(i + burst * 2) % colors.length]);
                paint.setAlpha(Math.round(230f * alpha));
                paint.setStrokeWidth(density * (i % 3 == 0 ? 2.4f : 1.8f));
                canvas.drawLine(cx + dx * distance * tail, cy + dy * distance * tail + drop,
                    x, y, paint);
                if (i % 4 == 0) canvas.drawCircle(x, y, density * 1.7f, paint);
            }
        }
        canvas.restoreToCount(saved);
    }
}
