package com.mureqo.aboutgradient;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Two intersecting arcs. The artwork is local and independent of the detected ROM. */
final class HeroArt extends Drawable {
    private static final Shader.TileMode CLAMP = Shader.TileMode.CLAMP;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path(), sun = new Path(), ribbon = new Path(), edge = new Path();
    private final Rect text = new Rect();
    private final float radius;
    private int protectedWidth, protectedHeight;
    private final Shader sky = new RadialGradient(994, 415, 875,
        new int[] {0xffac2f04, 0xff591205, 0xff1d0b09, 0xff08080b},
        new float[] {0, .38f, .74f, 1}, CLAMP);
    private final Shader hot = new LinearGradient(565, 605, 896, 4,
        new int[] {0xff700d16, 0xffd03105, 0xffff6608, 0xffffa12a, 0xffffd681},
        new float[] {0, .26f, .56f, .85f, 1}, CLAMP);
    private final Shader glow = new RadialGradient(485, 825, 635,
        new int[] {0xffff281b, 0x9cff2717, 0x00ff3710},
        new float[] {0, .42f, 1}, CLAMP);
    private final Shader spectrum = new LinearGradient(0, 695, 975, 996,
        new int[] {0xfffa3927, 0xffff2545, 0xffbb2679, 0xff663ecd, 0xff314ffd, 0xff68b2ff},
        new float[] {0, .2f, .42f, .63f, .84f, 1}, CLAMP);
    private final Shader depth = new LinearGradient(555, 741, 436, 1010,
        new int[] {0x00190a4d, 0x3414044e, 0xb304073f},
        new float[] {0, .42f, 1}, CLAMP);
    private final Shader rim = new LinearGradient(0, 0, 1000, 0,
        new int[] {0xffffa674, 0xffffd1ad, 0xffffb9dd, 0xffbac6ff, 0xffe6f4ff}, null, CLAMP);

    HeroArt(float radius) {
        this.radius = radius;
        // A 1000-unit canvas keeps both curves independent of device density.
        sun.moveTo(548, -8);
        sun.cubicTo(900, 97, 971, 437, 734, 649);
        sun.cubicTo(621, 755, 431, 824, 178, 850);
        sun.lineTo(1010, 1010);
        sun.lineTo(1010, -8);
        sun.close();

        edge.moveTo(-8, 807);
        edge.cubicTo(252, 659, 544, 659, 784, 798);
        edge.cubicTo(873, 850, 952, 908, 1010, 960);
        ribbon.set(edge);
        ribbon.lineTo(1010, 1010);
        ribbon.lineTo(-8, 1010);
        ribbon.close();
    }

    @Override protected void onBoundsChange(Rect b) {
        clip.reset();
        clip.addRoundRect(0, 0, b.width(), b.height(), radius, radius, Path.Direction.CW);
        paint.setStrokeWidth(Math.max(1.6f, radius * 39f / Math.max(1, b.width())));
    }

    /** Protect the actual text lines, including wrapped titles and enlarged text. */
    void protect(int l, int t, int r, int b, int width, int height) {
        if (protectedWidth == width && protectedHeight == height
            && text.left == l && text.right == r && text.top == t && text.bottom == b) return;
        protectedWidth = width;
        protectedHeight = height;
        text.set(l, t, r, b);
        float dx = Math.max(1, width * .26f), dy = Math.max(1, height * .27f);
        float x = dx / (r - l + 2 * dx), y = dy / (b - t + 2 * dy);
        Shader across = new LinearGradient(l - dx, 0, r + dx, 0,
            new int[] {0, 0xa6000000, 0xa6000000, 0}, new float[] {0, x, 1 - x, 1}, CLAMP);
        Shader down = new LinearGradient(0, t - dy, 0, b + dy,
            new int[] {0, Color.BLACK, Color.BLACK, 0}, new float[] {0, y, 1 - y, 1}, CLAMP);
        shade.setShader(new ComposeShader(across, down, PorterDuff.Mode.DST_IN));
        invalidateSelf();
    }

    @Override public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        int outer = canvas.save();
        canvas.translate(b.left, b.top);
        canvas.clipPath(clip);
        int art = canvas.save();
        canvas.scale(b.width() / 1000f, b.height() / 1000f);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(sky);
        canvas.drawRect(0, 0, 1000, 1000, paint);
        paint.setShader(hot);
        canvas.drawPath(sun, paint);
        paint.setShader(glow);
        canvas.drawRect(0, 0, 1000, 1000, paint);
        paint.setShader(spectrum);
        canvas.drawPath(ribbon, paint);
        paint.setShader(depth);
        canvas.drawPath(ribbon, paint);
        paint.setShader(rim);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawPath(edge, paint);
        canvas.restoreToCount(art);
        if (!text.isEmpty()) canvas.drawRect(0, 0, b.width(), b.height(), shade);
        canvas.restoreToCount(outer);
    }

    @Override public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        shade.setAlpha(alpha);
        invalidateSelf();
    }

    @Override public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
