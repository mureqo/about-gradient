package com.mureqo.aboutgradient;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Small, resource-free native layouts for the Settings process. */
final class CardLayout {
    private CardLayout() {}

    static final class Body extends LinearLayout {
        Body(Context c) {
            super(c);
            setOrientation(VERTICAL);
        }

        @Override protected void onMeasure(int width, int height) {
            if (MeasureSpec.getMode(width) != MeasureSpec.UNSPECIFIED) {
                int px = CardMetrics.bodyWidth(MeasureSpec.getSize(width),
                    getResources().getDisplayMetrics().density);
                width = MeasureSpec.makeMeasureSpec(px, MeasureSpec.EXACTLY);
            }
            super.onMeasure(width, height);
        }
    }

    static final class Banner extends LinearLayout {
        private final HeroArt art;
        private final BannerCelebration celebration;
        private android.animation.ValueAnimator animation;
        private float progress;

        Banner(Context c, int radius) {
            super(c);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER);
            art = new HeroArt(radius);
            setBackground(art);
            boolean dark = (c.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            celebration = new BannerCelebration(radius, c.getResources().getDisplayMetrics().density, dark);
            setFocusable(true);
            setOnLongClickListener(view -> {
                celebrate();
                return true;
            });
        }

        private void celebrate() {
            if (animation != null || !isAttachedToWindow()
                    || !android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(0f, 1f);
            animation = animator;
            animator.setDuration(CelebrationTiming.DURATION_MS);
            animator.setInterpolator(new android.view.animation.LinearInterpolator());
            animator.addUpdateListener(value -> {
                progress = (Float) value.getAnimatedValue();
                invalidate();
            });
            animator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator ended) {
                    if (animation != ended) return;
                    animation = null;
                    progress = 0f;
                    invalidate();
                }
            });
            animator.start();
        }

        @Override public void draw(Canvas canvas) {
            if (animation == null) {
                super.draw(canvas);
                return;
            }
            int alpha = Math.round(255f * CelebrationTiming.opacity(progress));
            if (alpha == 255) {
                super.draw(canvas);
            } else if (alpha > 0) {
                int layer = canvas.saveLayerAlpha(0f, 0f, getWidth(), getHeight(), alpha);
                super.draw(canvas);
                canvas.restoreToCount(layer);
            }
            celebration.draw(canvas, getWidth(), getHeight(), progress);
        }

        @Override protected void onDetachedFromWindow() {
            if (animation != null) animation.cancel();
            super.onDetachedFromWindow();
        }

        @Override protected void onMeasure(int width, int height) {
            super.onMeasure(width, height);
            if (MeasureSpec.getMode(height) == MeasureSpec.EXACTLY) return;
            int wanted = CardMetrics.bannerHeight(getMeasuredWidth(),
                getResources().getDisplayMetrics().density, getMeasuredHeight());
            int actual = resolveSize(wanted, height);
            if (actual > getMeasuredHeight())
                super.onMeasure(width, MeasureSpec.makeMeasureSpec(actual, MeasureSpec.EXACTLY));
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            int left = getWidth(), top = getHeight(), right = 0, bottom = 0;
            for (int i = 0; i < getChildCount(); i++) {
                TextView v = (TextView) getChildAt(i);
                Layout lines = v.getLayout();
                if (v.getVisibility() != VISIBLE || lines == null) continue;
                top = Math.min(top, v.getTop());
                bottom = Math.max(bottom, v.getBottom());
                int x = v.getLeft() + v.getCompoundPaddingLeft();
                for (int j = 0; j < lines.getLineCount(); j++) {
                    left = Math.min(left, x + (int) Math.floor(lines.getLineLeft(j)));
                    right = Math.max(right, x + (int) Math.ceil(lines.getLineRight(j)));
                }
            }
            if (right > left && bottom > top)
                art.protect(left, top, right, bottom, getWidth(), getHeight());
        }
    }

    static final class RomTitle extends TextView {
        private final Paint measure = new Paint();

        RomTitle(Context c) {
            super(c);
            setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            setTextColor(android.graphics.Color.WHITE);
            setAccessibilityHeading(true);
            setGravity(Gravity.CENTER);
            setTextAlignment(TEXT_ALIGNMENT_CENTER);
            setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED);
            setIncludeFontPadding(false);
        }

        @Override protected void onMeasure(int width, int height) {
            DisplayMetrics dm = getResources().getDisplayMetrics();
            float max = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 42, dm);
            float min = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 28, dm);
            measure.set(getPaint());
            measure.setTextSize(max);
            float need = measure.measureText(getText(), 0, getText().length());
            int room = MeasureSpec.getSize(width) - getCompoundPaddingLeft() - getCompoundPaddingRight();
            float size = room > 0 && need > room ? Math.max(min, max * (room - 1) / need) : max;
            if (Math.abs(getTextSize() - size) > .05f)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
            super.onMeasure(width, height);
        }
    }

    /** Reflow on pane resizes, without rebuilding the scroll container. */
    static final class Pair extends LinearLayout {
        private final boolean tiles;
        private final int gap;
        private int last = -1, lastDirection = -1;

        Pair(Context c, boolean tiles, int gap, View first, View second) {
            super(c);
            this.tiles = tiles;
            this.gap = gap;
            setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            addView(first, new LayoutParams(-1, -2));
            addView(second, new LayoutParams(-1, -2));
            if (!tiles) setScreenReaderFocusable(true);
        }

        @Override protected void onMeasure(int width, int height) {
            boolean stack = CardMetrics.stack(MeasureSpec.getSize(width),
                getResources().getDisplayMetrics().density,
                getResources().getConfiguration().fontScale, tiles);
            int mode = stack ? VERTICAL : HORIZONTAL;
            if (mode != last || getLayoutDirection() != lastDirection) {
                last = mode;
                lastDirection = getLayoutDirection();
                setOrientation(mode);
                LayoutParams a = (LayoutParams) getChildAt(0).getLayoutParams();
                LayoutParams b = (LayoutParams) getChildAt(1).getLayoutParams();
                a.width = b.width = stack ? LayoutParams.MATCH_PARENT : 0;
                a.height = b.height = !stack && tiles ? LayoutParams.MATCH_PARENT : LayoutParams.WRAP_CONTENT;
                a.weight = stack ? 0f : tiles ? 1f : .45f;
                b.weight = stack ? 0f : tiles ? 1f : .55f;
                a.bottomMargin = stack ? (tiles ? gap : gap / 3) : 0;
                a.leftMargin = !stack && getLayoutDirection() == LAYOUT_DIRECTION_RTL ? gap : 0;
                a.rightMargin = !stack && getLayoutDirection() != LAYOUT_DIRECTION_RTL ? gap : 0;
                if (!tiles) ((TextView) getChildAt(1)).setGravity(
                    (stack ? Gravity.START : Gravity.END) | Gravity.CENTER_VERTICAL);
            }
            super.onMeasure(width, height);
        }
    }

    static final class DeviceMark extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        DeviceMark(Context c, int color) {
            super(c);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.7f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(color);
        }

        @Override protected void onDraw(Canvas canvas) {
            int state = canvas.save();
            canvas.scale(getWidth() / 18f, getHeight() / 22f);
            canvas.drawRoundRect(2.5f, 1.5f, 15.5f, 20.5f, 3f, 3f, paint);
            canvas.drawLine(7, 17.4f, 11, 17.4f, paint);
            canvas.restoreToCount(state);
        }
    }

    static final class StorageBar extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int track, fill;
        private final float used;

        StorageBar(Context c, int track, int fill, double used) {
            super(c);
            this.track = track;
            this.fill = fill;
            this.used = (float) used;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            float r = h / 2f;
            paint.setColor(track);
            canvas.drawRoundRect(0, 0, w, h, r, r, paint);
            if (used <= 0) return;
            float size = used * w;
            float left = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? w - size : 0;
            paint.setColor(fill);
            canvas.drawRoundRect(left, 0, left + size, h, r, r, paint);
        }
    }
}
