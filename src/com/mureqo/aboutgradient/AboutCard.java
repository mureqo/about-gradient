package com.mureqo.aboutgradient;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.text.Layout;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ScrollView;
import android.widget.TextView;

public final class AboutCard {
    private final Context c;
    private final DeviceFacts facts;
    private final boolean dark;
    private final int bg, card, fg, sub, line, accent;

    public AboutCard(Context c) {
        this.c = c;
        facts = new DeviceFacts(c);
        Configuration config = c.getResources().getConfiguration();
        dark = (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        bg = dark ? 0xff111214 : 0xfff5f5f7;
        card = dark ? 0xff202124 : Color.WHITE;
        fg = dark ? 0xfff5f5f7 : 0xff191a1e;
        sub = dark ? 0xffbcc0c8 : 0xff575a64;
        line = dark ? 0xff36373b : 0xffe9e9ee;
        accent = dark ? 0xff90b5ff : 0xff245bc0;
    }

    private String t(String ru, String en) { return facts.t(ru, en); }
    private int dp(int n) { return Math.round(n * c.getResources().getDisplayMetrics().density); }

    private TextView text(String value, int sp, int color) {
        TextView v = new TextView(c);
        v.setText(value);
        v.setTextSize(sp);
        v.setTextColor(color);
        v.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        v.setIncludeFontPadding(false);
        v.setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED);
        return v;
    }

    private TextView centered(String value, int sp) {
        TextView v = text(value, sp, Color.WHITE);
        v.setGravity(Gravity.CENTER);
        v.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        return v;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(dp(radius));
        surface.setColor(color);
        return surface;
    }

    private void add(LinearLayout parent, View child, int gap) {
        LayoutParams p = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(gap);
        parent.addView(child, p);
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout section() {
        LinearLayout l = column();
        l.setBackground(shape(card, 17));
        return l;
    }

    private LinearLayout tile() {
        LinearLayout v = section();
        v.setPadding(dp(14), dp(14), dp(14), dp(14));
        v.setMinimumHeight(dp(99));
        v.setScreenReaderFocusable(true);
        v.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        return v;
    }

    private View summaries(String model) {
        LinearLayout device = tile();
        LinearLayout heading = new LinearLayout(c);
        heading.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        LayoutParams icon = new LayoutParams(dp(18), dp(22));
        icon.setMarginEnd(dp(6));
        heading.addView(new CardLayout.DeviceMark(c, accent), icon);
        heading.addView(text(t("Модель", "Model"), 13, sub), new LayoutParams(0, -2, 1));
        add(device, heading, 0);
        add(device, text(model, 16, fg), 9);

        DeviceFacts.Space space = facts.storage();
        LinearLayout disk = tile();
        add(disk, text(t("Хранилище", "Storage"), 13, sub), 0);
        add(disk, text(space.text, 14, fg), 7);
        if (space.fraction >= 0) {
            LayoutParams bar = new LayoutParams(LayoutParams.MATCH_PARENT, dp(5));
            bar.topMargin = dp(10);
            disk.addView(new CardLayout.StorageBar(c, dark ? 0xff42454b : 0xffe1e6f0,
                accent, space.fraction), bar);
        }
        return new CardLayout.Pair(c, true, dp(9), device, disk);
    }

    private TextView row(LinearLayout group, String key, String value) {
        if (group.getChildCount() != 0) {
            View rule = new View(c);
            rule.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            rule.setBackgroundColor(line);
            LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, 1);
            params.leftMargin = params.rightMargin = dp(16);
            group.addView(rule, params);
        }
        TextView label = text(key, 15, fg), data = text(value, 14, sub);
        CardLayout.Pair pair = new CardLayout.Pair(c, false, dp(10), label, data);
        pair.setPadding(dp(16), dp(12), dp(16), dp(12));
        pair.setMinimumHeight(dp(48));
        add(group, pair, 0);
        return data;
    }

    private Button originalButton(Runnable original) {
        Button open = new Button(c);
        open.setAllCaps(false);
        open.setText(t("Штатные сведения об устройстве", "Original device information"));
        open.setTextColor(accent);
        open.setTextSize(15);
        open.setPadding(dp(12), dp(12), dp(12), dp(12));
        open.setMinHeight(dp(52));
        open.setSingleLine(false);
        open.setFocusable(true);
        open.setStateListAnimator(null);
        int active = dark ? 0xff27344a : 0xffedf3fe;
        GradientDrawable focus = shape(active, 16);
        focus.setStroke(dp(2), accent);
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused}, focus);
        states.addState(new int[]{android.R.attr.state_hovered}, shape(active, 16));
        states.addState(new int[0], shape(card, 16));
        open.setBackground(new RippleDrawable(ColorStateList.valueOf(
            dark ? 0x24ffffff : 0x20245bc0), states, shape(Color.WHITE, 16)));
        open.setOnClickListener(v -> original.run());
        return open;
    }

    public View build(Runnable original) { return build(original, true); }

    public View build(Runnable original, boolean showHeading) {
        ScrollView scroll = new ViewportScroll(c);
        scroll.setBackgroundColor(bg);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout wrapper = column();
        wrapper.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(wrapper, new ScrollView.LayoutParams(-1, -2));
        CardLayout.Body body = new CardLayout.Body(c);
        body.setPadding(dp(14), dp(8), dp(14), dp(26));
        wrapper.addView(body, new LayoutParams(-2, -2));
        if (showHeading) {
            TextView title = text(t("Об устройстве", "About device"), 26, fg);
            title.setAccessibilityHeading(true);
            add(body, title, 0);
        }

        String model = facts.present(Build.MODEL);
        String android = RomIdentity.clean(Build.VERSION.RELEASE);
        CardLayout.Banner banner = new CardLayout.Banner(c, dp(21));
        banner.setPadding(dp(16), dp(26), dp(16), dp(24));
        add(banner, centered(model, 13), 0);
        CardLayout.RomTitle name = new CardLayout.RomTitle(c);
        name.setText("Android");
        add(banner, name, 21);
        TextView version = centered(t("Версия ", "Version ") + android, 15);
        version.setVisibility(android.isEmpty() ? View.GONE : View.VISIBLE);
        add(banner, version, 9);
        TextView system = centered(android.isEmpty() ? "Android" : "Android " + android, 14);
        system.setVisibility(View.GONE);
        add(banner, system, 5);
        add(body, banner, showHeading ? 12 : 0);
        add(body, summaries(model), 10);

        LinearLayout specs = section();
        String chip = facts.chip();
        row(specs, chip.isEmpty() ? t("Платформа", "Hardware platform") : t("Процессор", "Processor"),
            chip.isEmpty() ? facts.present(Build.HARDWARE) : chip);
        row(specs, t("Оперативная память", "System RAM"), facts.ram());
        String display = facts.displayMode();
        if (!display.isEmpty()) row(specs, t("Экран", "Display mode"), display);
        String charge = facts.charge();
        if (!charge.isEmpty()) row(specs, t("Заряд батареи", "Battery charge"), charge);
        TextView camera = c.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
            ? row(specs, t("Матрица камеры", "Camera pixel array"), t("Проверка…", "Checking…")) : null;
        row(specs, t("Производитель", "Manufacturer"), facts.present(Build.MANUFACTURER));
        add(body, specs, 10);

        LinearLayout software = section();
        row(software, t("Номер сборки", "Build number"), facts.present(Build.DISPLAY));
        row(software, t("Обновление безопасности", "Security patch"), facts.present(Build.VERSION.SECURITY_PATCH));
        add(body, software, 10);
        add(body, originalButton(original), 12);

        Thread worker = new Thread(() -> {
            RomIdentity.Info rom;
            try {
                rom = RomIdentity.detect(DeviceFacts::readProp, Build.DISPLAY);
            } catch (Exception unavailable) {
                rom = RomIdentity.detect(ignored -> "", "");
            }
            final RomIdentity.Info info = rom;
            name.post(() -> {
                name.setText(info.name);
                boolean plain = "Android".equalsIgnoreCase(info.name);
                String number = plain ? android : info.version;
                if (!number.isEmpty()) {
                    version.setText(t("Версия ", "Version ") + number);
                }
                version.setVisibility(number.isEmpty() ? View.GONE : View.VISIBLE);
                system.setVisibility(plain ? View.GONE : View.VISIBLE);
            });
            if (camera != null && !Thread.currentThread().isInterrupted()) {
                String result = facts.cameras();
                camera.post(() -> camera.setText(result.isEmpty() ? facts.present("") : result));
            }
        }, "about-device-read");
        worker.setDaemon(true);
        scroll.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                if (worker.getState() == Thread.State.NEW) worker.start();
            }
            @Override public void onViewDetachedFromWindow(View view) { worker.interrupt(); }
        });
        return scroll;
    }
}
