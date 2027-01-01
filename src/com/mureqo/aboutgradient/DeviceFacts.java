package com.mureqo.aboutgradient;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.util.Size;
import android.view.Display;
import android.view.WindowManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Values are read from this device. Missing measurements stay absent. */
final class DeviceFacts {
    private final Context context;
    private final Locale locale;
    private final boolean russian;

    DeviceFacts(Context context) {
        this.context = context;
        locale = context.getResources().getConfiguration().getLocales().get(0);
        russian = "ru".equals(locale.getLanguage());
    }

    String t(String ru, String en) { return russian ? ru : en; }

    String present(String raw) {
        String value = RomIdentity.clean(raw);
        return value.isEmpty() ? t("Нет данных", "Not reported") : value;
    }

    static String readProp(String key) {
        if (Thread.currentThread().isInterrupted()) return "";
        if (!key.matches("ro\\.[a-zA-Z0-9_.]+") && !key.equals("org.evolution.version")
            && !key.equals("org.pixelexperience.version")) return "";
        Process process = null;
        try {
            process = new ProcessBuilder("/system/bin/getprop", key).redirectErrorStream(true).start();
            if (!process.waitFor(600, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                return "";
            }
            if (process.exitValue() != 0) return "";
            try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                return RomIdentity.clean(r.readLine());
            }
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            return "";
        } catch (Exception unavailable) {
            return "";
        } finally {
            if (process != null) process.destroy();
        }
    }

    String chip() {
        return ChipIdentity.resolve(Build.VERSION.SDK_INT >= 31 ? Build.SOC_MANUFACTURER : "",
            Build.VERSION.SDK_INT >= 31 ? Build.SOC_MODEL : "", Build.HARDWARE, Build.DEVICE,
            Build.MODEL, Build.MANUFACTURER);
    }

    String ram() {
        try {
            ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
            context.getSystemService(ActivityManager.class).getMemoryInfo(info);
            if (info.totalMem > 0) return String.format(locale, "%.1f %s",
                info.totalMem / 1073741824.0, t("ГиБ", "GiB"));
        } catch (Exception unavailable) { /* Report missing below. */ }
        return present("");
    }

    static final class Space {
        final double fraction;
        final String text;
        Space(double fraction, String text) { this.fraction = fraction; this.text = text; }
    }

    Space storage() {
        try {
            StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
            long total = fs.getTotalBytes(), free = fs.getFreeBytes();
            double fraction = CardMetrics.usedFraction(total, free);
            if (fraction >= 0) return new Space(fraction, String.format(locale, "%.1f / %.1f %s",
                (total - free) / 1e9, total / 1e9, t("ГБ", "GB")));
        } catch (Exception unavailable) { /* An unknown capacity has no progress bar. */ }
        return new Space(-1, present(""));
    }

    String charge() {
        try {
            Intent status = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (status == null || !status.getBooleanExtra(BatteryManager.EXTRA_PRESENT, false)) return "";
            int value = context.getSystemService(BatteryManager.class)
                .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            if (value >= 0 && value <= 100) return value + "%";
        } catch (Exception unavailable) { /* No estimate from the device model. */ }
        return "";
    }

    @SuppressWarnings("deprecation")
    String displayMode() {
        try {
            Display.Mode mode = context.getSystemService(WindowManager.class).getDefaultDisplay().getMode();
            int w = mode.getPhysicalWidth(), h = mode.getPhysicalHeight();
            float hz = mode.getRefreshRate();
            if (w > 0 && h > 0 && Float.isFinite(hz) && hz > 0)
                return String.format(locale, "%d × %d · %.0f %s", w, h, hz, t("Гц", "Hz"));
        } catch (Exception unavailable) { /* Omit the row. */ }
        return "";
    }

    String cameras() {
        try {
            CameraManager manager = context.getSystemService(CameraManager.class);
            long rear = 0, front = 0;
            for (String id : manager.getCameraIdList()) {
                CameraCharacteristics info = manager.getCameraCharacteristics(id);
                Size size = info.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE);
                Integer lens = info.get(CameraCharacteristics.LENS_FACING);
                if (size == null || lens == null) continue;
                long pixels = (long) size.getWidth() * size.getHeight();
                if (lens == CameraCharacteristics.LENS_FACING_BACK) rear = Math.max(rear, pixels);
                if (lens == CameraCharacteristics.LENS_FACING_FRONT) front = Math.max(front, pixels);
            }
            String text = "";
            if (rear > 0) text = String.format(locale, t("Задняя %.1f Мп", "Rear %.1f MP"), rear / 1e6);
            if (front > 0) text += (text.isEmpty() ? "" : "\n")
                + String.format(locale, t("Передняя %.1f Мп", "Front %.1f MP"), front / 1e6);
            return text;
        } catch (Exception unavailable) {
            return "";
        }
    }
}
