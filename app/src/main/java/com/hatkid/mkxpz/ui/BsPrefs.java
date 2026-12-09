package com.hatkid.mkxpz.ui;

import android.content.Context;

import com.hatkid.mkxpz.AppPaths;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Cross-process JSON preferences shared between BsHubActivity (main) and MainActivity (:game).
 */
public final class BsPrefs
{
    private BsPrefs() {}

    private static File file(Context ctx)
    {
        return new File(AppPaths.runtime(ctx), "bs_settings.json");
    }

    private static JSONObject read(Context ctx)
    {
        try {
            File f = file(ctx);
            if (!f.isFile()) return new JSONObject();
            try (InputStream in = new FileInputStream(f)) {
                byte[] b = new byte[(int) f.length()];
                int n = 0;
                while (n < b.length) {
                    int r = in.read(b, n, b.length - n);
                    if (r < 0) break;
                    n += r;
                }
                return new JSONObject(new String(b, 0, n, "UTF-8"));
            }
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static synchronized void write(Context ctx, JSONObject o)
    {
        try (FileOutputStream fos = new FileOutputStream(file(ctx))) {
            fos.write(o.toString(2).getBytes("UTF-8"));
        } catch (Exception ignored) {}
    }

    public static boolean isEn(Context ctx) { return "en".equals(read(ctx).optString("lang", "ru")); }
    public static void setEn(Context ctx, boolean en)
    {
        JSONObject o = read(ctx);
        try {
            o.put("lang", en ? "en" : "ru");
            o.put("ru_buttons", !en);
        } catch (Exception ignored) {}
        write(ctx, o);
    }

    public static boolean isModerateAspect(Context ctx) { return read(ctx).optBoolean("moderate_aspect", true); }
    public static void setModerateAspect(Context ctx, boolean mod)
    {
        JSONObject o = read(ctx);
        try { o.put("moderate_aspect", mod); } catch (Exception ignored) {}
        write(ctx, o);
    }

    public static boolean isStickMode(Context ctx) { return read(ctx).optBoolean("stick_mode", true); }
    public static void setStickMode(Context ctx, boolean stick)
    {
        JSONObject o = read(ctx);
        try { o.put("stick_mode", stick); } catch (Exception ignored) {}
        write(ctx, o);
    }

    public static boolean isRuButtons(Context ctx) { return read(ctx).optBoolean("ru_buttons", false); }
    public static void setRuButtons(Context ctx, boolean ru)
    {
        JSONObject o = read(ctx);
        try { o.put("ru_buttons", ru); } catch (Exception ignored) {}
        write(ctx, o);
    }

    public static boolean is120Hz(Context ctx) { return read(ctx).optBoolean("hz_120", true); }
    public static void set120Hz(Context ctx, boolean on)
    {
        JSONObject o = read(ctx);
        try { o.put("hz_120", on); } catch (Exception ignored) {}
        write(ctx, o);
    }

    public static boolean isShowFps(Context ctx) { return read(ctx).optBoolean("show_fps", false); }
    public static void setShowFps(Context ctx, boolean show)
    {
        JSONObject o = read(ctx);
        try { o.put("show_fps", show); } catch (Exception ignored) {}
        write(ctx, o);
    }
}
