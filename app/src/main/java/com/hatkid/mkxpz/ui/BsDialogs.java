package com.hatkid.mkxpz.ui;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hatkid.mkxpz.AppPaths;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 * Unified Material Design 3 dialogs (porcelain milk & velvet black) for Hub and in-game UI.
 */
public final class BsDialogs
{
    private static final int BG_CARD        = 0xFF1D1C1A;
    private static final int BG_ROW         = 0xFF252320;
    private static final int BG_TONAL       = 0xFF2A2825;
    private static final int STROKE_SUBTLE  = 0xFF3A3631;
    private static final int MILK_PRIMARY   = 0xFFDDD8CE;
    private static final int ON_MILK        = 0xFF141414;
    private static final int TEXT_PRIMARY   = 0xFFEAE5DC;
    private static final int TEXT_SECONDARY = 0xFF9E988E;

    public static final String[][] ACH_LIST = {
        {"first_step", "Пробуждение в тумане — Начать путь"},
        {"name_chosen", "Имя заблудшего — Ввести имя героя"},
        {"first_save", "У костра — Сохранить игру"},
        {"first_battle", "Первая кровь — Вступить в первый бой"},
        {"first_victory", "Выживший — Победить в бою"},
        {"souls_1000", "Собиратель душ I — 1 000 душ"},
        {"souls_10000", "Собиратель душ II — 10 000 душ"},
        {"souls_50000", "Собиратель душ III — 50 000 душ"},
        {"souls_100000", "Повелитель душ — 100 000 душ"},
        {"lvl_5", "Закалка I — 5 уровень"},
        {"lvl_10", "Закалка II — 10 уровень"},
        {"lvl_20", "Закалка III — 20 уровень"},
        {"lvl_35", "Ветеран тумана — 35 уровень"},
        {"lvl_50", "Нежить-ветеран — 50 уровень"},
        {"lvl_75", "Полубог — 75 уровень"},
        {"lvl_99", "Предел силы — 99 уровень"},
        {"steps_100", "Первые шаги — 100 шагов"},
        {"steps_1000", "Странник — 1 000 шагов"},
        {"steps_5000", "Исследователь — 5 000 шагов"},
        {"steps_15000", "Неутомимый путник — 15 000 шагов"},
        {"time_1h", "Час во тьме — 1 час в игре"},
        {"time_5h", "Пять часов безумия — 5 часов"},
        {"time_10h", "Глубокое погружение — 10 часов"},
        {"time_20h", "Пленник сказки — 20 часов"},
        {"items_10", "Барахольщик I — 10 предметов"},
        {"items_30", "Барахольщик II — 30 предметов"},
        {"items_60", "Коллекционер — 60 предметов"},
        {"weapons_5", "Арсенал I — 5 видов оружия"},
        {"weapons_15", "Арсенал II — 15 видов оружия"},
        {"weapons_30", "Мастер клинка — 30 видов оружия"},
        {"armors_5", "Защита I — 5 элементов брони"},
        {"armors_15", "Защита II — 15 элементов брони"},
        {"armors_30", "Непробиваемый — 30 элементов брони"},
        {"party_2", "Не один в темноте — 2 в отряде"},
        {"party_3", "Отряд обречённых — 3 в отряде"},
        {"party_4", "Полный состав — 4 в отряде"},
        {"battles_10", "Охотник I — 10 боёв"},
        {"battles_50", "Охотник II — 50 боёв"},
        {"battles_150", "Жнец — 150 боёв"},
        {"battles_300", "Воплощение битвы — 300 боёв"},
        {"saves_5", "Осторожность — 5 сохранений"},
        {"saves_25", "Привычка к костру — 25 сохранений"},
        {"saves_50", "Хранитель пламени — 50 сохранений"},
        {"hp_500", "Крепкое тело I — 500 макс. HP"},
        {"hp_1500", "Крепкое тело II — 1 500 макс. HP"},
        {"hp_5000", "Титаническая плоть — 5 000 макс. HP"},
        {"mp_200", "Тайное знание I — 200 макс. MP"},
        {"mp_500", "Тайное знание II — 500 макс. MP"},
        {"atk_100", "Сокрушитель I — 100 атаки"},
        {"atk_300", "Сокрушитель II — 300 атаки"},
        {"atk_700", "Клинок рока — 700 атаки"},
        {"def_100", "Бастион I — 100 защиты"},
        {"def_300", "Бастион II — 300 защиты"},
        {"mat_100", "Чародей I — 100 маг. атаки"},
        {"mat_300", "Чародей II — 300 маг. атаки"},
        {"agi_100", "Тень — 100 ловкости"},
        {"luk_100", "Любимец судьбы — 100 удачи"},
        {"skills_10", "Ученик — 10 навыков"},
        {"skills_25", "Магистр — 25 навыков"},
        {"skills_50", "Всезнающий — 50 навыков"},
        {"rich_equip", "Полная экипировка — Все слоты заняты"},
        {"deep_explore", "Забытые тропы — 10 локаций"},
        {"world_walker", "Знаток королевства — 25 локаций"},
        {"cartographer", "Картограф тумана — 50 локаций"},
        {"true_hunter", "Властелин Black Souls — 50 достижений"}
    };

    private BsDialogs() {}

    public static String iconForAch(String id)
    {
        if (id.startsWith("souls_")) return "❖";
        if (id.startsWith("lvl_") || id.equals("true_hunter")) return "♛";
        if (id.startsWith("battle") || id.startsWith("first_battle") || id.startsWith("first_victory") || id.startsWith("atk_") || id.startsWith("weapons_")) return "⚔";
        if (id.startsWith("def_") || id.startsWith("armors_") || id.equals("rich_equip")) return "⛨";
        if (id.startsWith("save") || id.equals("first_save")) return "🜂";
        if (id.startsWith("steps_") || id.equals("first_step") || id.equals("deep_explore") || id.equals("world_walker") || id.equals("cartographer")) return "✦";
        if (id.startsWith("time_")) return "⌛";
        if (id.startsWith("hp_") || id.startsWith("mp_") || id.startsWith("mat_") || id.startsWith("skills_")) return "✧";
        if (id.startsWith("party_")) return "♟";
        return "★";
    }

    public static File achievementsFile(Context ctx)
    {
        return new File(AppPaths.runtime(ctx), "bs_achievements.json");
    }

    public static JSONObject readAchievements(Context ctx)
    {
        try {
            File f = achievementsFile(ctx);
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

    private static int dp(Context ctx, int v)
    {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    private static Drawable pillBg(Context ctx, int fill, int stroke, int radiusDp, boolean ripple)
    {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(ctx, radiusDp));
        if (stroke != 0) bg.setStroke(Math.max(1, dp(ctx, 1)), stroke);
        if (ripple && Build.VERSION.SDK_INT >= 21) {
            int rc = (fill == MILK_PRIMARY) ? 0x33141414 : 0x26DDD8CE;
            return new RippleDrawable(ColorStateList.valueOf(rc), bg, null);
        }
        return bg;
    }

    private static TextView txt(Context ctx, String s, float sp, int color, boolean bold)
    {
        TextView tv = new TextView(ctx);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static TextView pillBtn(Context ctx, String label, boolean primary, View.OnClickListener l)
    {
        TextView b = txt(ctx, label, 13, primary ? ON_MILK : MILK_PRIMARY, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(pillBg(ctx, primary ? MILK_PRIMARY : BG_TONAL, primary ? 0 : STROKE_SUBTLE, 20, true));
        b.setPadding(dp(ctx, 18), dp(ctx, 10), dp(ctx, 18), dp(ctx, 10));
        b.setClickable(true);
        b.setOnClickListener(l);
        return b;
    }

    private static Dialog createBase(Context ctx, View content, int maxWidthDp)
    {
        Dialog d = new Dialog(ctx);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(content);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = ctx.getResources().getDisplayMetrics().widthPixels;
            int width = Math.min(dp(ctx, maxWidthDp), (int) (sw * 0.90f));
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        return d;
    }

    public static void showMessage(Context ctx, String title, String message, String okLabel)
    {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(pillBg(ctx, BG_CARD, STROKE_SUBTLE, 28, false));
        int p = dp(ctx, 22);
        root.setPadding(p, p, p, dp(ctx, 18));

        TextView t = txt(ctx, title, 19, MILK_PRIMARY, true);
        root.addView(t);

        TextView m = txt(ctx, message, 14, TEXT_PRIMARY, false);
        m.setLineSpacing(dp(ctx, 3), 1f);
        m.setPadding(0, dp(ctx, 12), 0, dp(ctx, 20));
        root.addView(m);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);

        final Dialog d = createBase(ctx, root, 400);
        actions.addView(pillBtn(ctx, okLabel, true, v -> d.dismiss()));
        root.addView(actions);
        d.show();
    }

    public static void showConfirm(Context ctx, String title, String message, String cancelLabel, String okLabel, Runnable onConfirm)
    {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(pillBg(ctx, BG_CARD, STROKE_SUBTLE, 28, false));
        int p = dp(ctx, 22);
        root.setPadding(p, p, p, dp(ctx, 18));

        root.addView(txt(ctx, title, 19, MILK_PRIMARY, true));

        TextView m = txt(ctx, message, 14, TEXT_PRIMARY, false);
        m.setLineSpacing(dp(ctx, 3), 1f);
        m.setPadding(0, dp(ctx, 12), 0, dp(ctx, 20));
        root.addView(m);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);

        final Dialog d = createBase(ctx, root, 380);
        TextView btnCancel = pillBtn(ctx, cancelLabel, false, v -> d.dismiss());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.rightMargin = dp(ctx, 10);
        actions.addView(btnCancel, clp);

        actions.addView(pillBtn(ctx, okLabel, true, v -> {
            d.dismiss();
            if (onConfirm != null) onConfirm.run();
        }));
        root.addView(actions);
        d.show();
    }

    public static void showAchievements(Context ctx, Runnable onReset)
    {
        JSONObject unlocked = readAchievements(ctx);
        int got = 0;
        for (String[] row : ACH_LIST)
            if (unlocked.optBoolean(row[0], false)) got++;

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(pillBg(ctx, BG_CARD, STROKE_SUBTLE, 28, false));
        int p = dp(ctx, 20);
        root.setPadding(p, dp(ctx, 18), p, dp(ctx, 16));

        // Header
        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.addView(txt(ctx, "Достижения", 19, MILK_PRIMARY, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView countBadge = txt(ctx, got + " / " + ACH_LIST.length, 12, ON_MILK, true);
        countBadge.setBackground(pillBg(ctx, MILK_PRIMARY, 0, 100, false));
        countBadge.setPadding(dp(ctx, 12), dp(ctx, 4), dp(ctx, 12), dp(ctx, 4));
        hdr.addView(countBadge);
        root.addView(hdr);

        // Progress bar
        FrameLayout track = new FrameLayout(ctx);
        track.setBackground(pillBg(ctx, BG_TONAL, 0, 100, false));
        View fill = new View(ctx);
        fill.setBackground(pillBg(ctx, MILK_PRIMARY, 0, 100, false));
        track.addView(fill, new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 6));
        tlp.topMargin = dp(ctx, 12);
        tlp.bottomMargin = dp(ctx, 12);
        root.addView(track, tlp);

        final int unlockedCount = got;
        track.post(() -> {
            int tw = track.getWidth();
            if (tw > 0) {
                ViewGroup.LayoutParams flp = fill.getLayoutParams();
                flp.width = (int) (tw * Math.min(1f, unlockedCount / (float) ACH_LIST.length));
                fill.setLayoutParams(flp);
            }
        });

        // Scrollable list
        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);

        for (String[] row : ACH_LIST) {
            boolean ok = unlocked.optBoolean(row[0], false);
            String[] parts = row[1].split(" — ", 2);
            String name = parts[0];
            String desc = parts.length > 1 ? parts[1] : "";

            LinearLayout item = new LinearLayout(ctx);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setBackground(pillBg(ctx, ok ? BG_ROW : 0xFF181715, ok ? STROKE_SUBTLE : 0, 16, false));
            item.setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
            item.setAlpha(ok ? 1f : 0.55f);

            TextView badge = txt(ctx, ok ? iconForAch(row[0]) : "○", 16, ok ? ON_MILK : TEXT_SECONDARY, true);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(pillBg(ctx, ok ? MILK_PRIMARY : BG_TONAL, 0, 12, false));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(ctx, 34), dp(ctx, 34));
            blp.rightMargin = dp(ctx, 12);
            item.addView(badge, blp);

            LinearLayout col = new LinearLayout(ctx);
            col.setOrientation(LinearLayout.VERTICAL);
            col.addView(txt(ctx, name, 13, ok ? MILK_PRIMARY : TEXT_PRIMARY, true));
            if (!desc.isEmpty())
                col.addView(txt(ctx, desc, 11, TEXT_SECONDARY, false));
            item.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ilp.bottomMargin = dp(ctx, 6);
            list.addView(item, ilp);
        }
        scroll.addView(list);

        int sh = ctx.getResources().getDisplayMetrics().heightPixels;
        int listH = Math.min(dp(ctx, 380), (int) (sh * 0.52f));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, listH);
        slp.bottomMargin = dp(ctx, 14);
        root.addView(scroll, slp);

        // Footer buttons
        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);

        final Dialog d = createBase(ctx, root, 440);
        TextView btnReset = pillBtn(ctx, "Сбросить", false, v -> {
            d.dismiss();
            showConfirm(ctx, "Сбросить достижения?", "Весь прогресс по 65 достижениям будет очищен.", "Отмена", "Сбросить", () -> {
                achievementsFile(ctx).delete();
                if (onReset != null) onReset.run();
            });
        });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.rightMargin = dp(ctx, 10);
        actions.addView(btnReset, rlp);

        actions.addView(pillBtn(ctx, "Закрыть", true, v -> d.dismiss()));
        root.addView(actions);
        d.show();
    }
}
