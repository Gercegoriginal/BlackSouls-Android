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
import android.view.MotionEvent;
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
 * Unified Material Design 3 dialogs (RU / EN) with smooth animations.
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

    // {id, ruTitle, ruDesc, enTitle, enDesc}
    public static final String[][] ACH_LIST = {
        {"first_step",     "Пробуждение в тумане",  "Начать путь в мире Black Souls",       "Awakening in the Fog",   "Begin your journey in Black Souls"},
        {"name_chosen",    "Имя заблудшего",        "Ввести имя главного героя",            "Name of the Lost",       "Choose the protagonist's name"},
        {"first_save",     "У костра",              "Сохранить игру у костра",              "By the Bonfire",         "Save your game at a bonfire"},
        {"first_battle",   "Первая кровь",          "Вступить в первый бой",                "First Blood",            "Enter your first battle"},
        {"first_victory",  "Выживший",              "Одержать первую победу",               "Survivor",               "Win your first battle"},
        {"souls_1000",     "Собиратель душ I",      "Накопить 1 000 душ",                   "Soul Collector I",       "Hold 1,000 Souls"},
        {"souls_10000",    "Собиратель душ II",     "Накопить 10 000 душ",                  "Soul Collector II",      "Hold 10,000 Souls"},
        {"souls_50000",    "Собиратель душ III",    "Накопить 50 000 душ",                  "Soul Collector III",     "Hold 50,000 Souls"},
        {"souls_100000",   "Повелитель душ",        "Накопить 100 000 душ",                 "Lord of Souls",          "Hold 100,000 Souls"},
        {"lvl_5",          "Закалка I",             "Достичь 5 уровня",                     "Tempered I",             "Reach Level 5"},
        {"lvl_10",         "Закалка II",            "Достичь 10 уровня",                    "Tempered II",            "Reach Level 10"},
        {"lvl_20",         "Закалка III",           "Достичь 20 уровня",                    "Tempered III",           "Reach Level 20"},
        {"lvl_35",         "Ветеран тумана",        "Достичь 35 уровня",                    "Fog Veteran",            "Reach Level 35"},
        {"lvl_50",         "Нежить-ветеран",        "Достичь 50 уровня",                    "Undead Veteran",         "Reach Level 50"},
        {"lvl_75",         "Полубог",               "Достичь 75 уровня",                    "Demigod",                "Reach Level 75"},
        {"lvl_99",         "Предел силы",           "Достичь 99 уровня",                    "Pinnacle of Power",      "Reach Level 99"},
        {"steps_100",      "Первые шаги",           "Пройти 100 шагов",                     "First Steps",            "Walk 100 steps"},
        {"steps_1000",     "Странник",              "Пройти 1 000 шагов",                   "Wanderer",               "Walk 1,000 steps"},
        {"steps_5000",     "Исследователь",         "Пройти 5 000 шагов",                   "Explorer",               "Walk 5,000 steps"},
        {"steps_15000",    "Неутомимый путник",     "Пройти 15 000 шагов",                  "Relentless Traveler",    "Walk 15,000 steps"},
        {"time_1h",        "Час во тьме",           "Провести в игре 1 час",                "An Hour in Darkness",    "Play for 1 hour"},
        {"time_5h",        "Пять часов безумия",    "Провести в игре 5 часов",              "Five Hours of Madness",  "Play for 5 hours"},
        {"time_10h",       "Глубокое погружение",   "Провести в игре 10 часов",             "Deep Immersion",         "Play for 10 hours"},
        {"time_20h",       "Пленник сказки",        "Провести в игре 20 часов",             "Prisoner of the Tale",   "Play for 20 hours"},
        {"items_10",       "Барахольщик I",         "Собрать 10 разных предметов",          "Hoarder I",              "Collect 10 different items"},
        {"items_30",       "Барахольщик II",        "Собрать 30 разных предметов",          "Hoarder II",             "Collect 30 different items"},
        {"items_60",       "Коллекционер",          "Собрать 60 разных предметов",          "Collector",              "Collect 60 different items"},
        {"weapons_5",      "Арсенал I",             "Собрать 5 видов оружия",               "Arsenal I",              "Collect 5 weapons"},
        {"weapons_15",     "Арсенал II",            "Собрать 15 видов оружия",              "Arsenal II",             "Collect 15 weapons"},
        {"weapons_30",     "Мастер клинка",         "Собрать 30 видов оружия",              "Blade Master",           "Collect 30 weapons"},
        {"armors_5",       "Защита I",              "Собрать 5 элементов брони",            "Bulwark I",              "Collect 5 pieces of armor"},
        {"armors_15",      "Защита II",             "Собрать 15 элементов брони",           "Bulwark II",             "Collect 15 pieces of armor"},
        {"armors_30",      "Непробиваемый",         "Собрать 30 элементов брони",           "Impenetrable",           "Collect 30 pieces of armor"},
        {"party_2",        "Не один в темноте",     "Принять спутника в отряд",             "Not Alone in the Dark",  "Have 2 members in your party"},
        {"party_3",        "Отряд обречённых",      "Собрать 3 персонажей в отряде",        "Doomed Trio",            "Have 3 members in your party"},
        {"party_4",        "Полный состав",         "Собрать полный отряд из 4 героев",     "Full Party",             "Have 4 members in your party"},
        {"battles_10",     "Охотник I",             "Провести 10 боёв",                     "Hunter I",               "Fight 10 battles"},
        {"battles_50",     "Охотник II",            "Провести 50 боёв",                     "Hunter II",              "Fight 50 battles"},
        {"battles_150",    "Жнец",                  "Провести 150 боёв",                    "Reaper",                 "Fight 150 battles"},
        {"battles_300",    "Воплощение битвы",      "Провести 300 боёв",                    "Avatar of War",          "Fight 300 battles"},
        {"saves_5",        "Осторожность",          "Сохраниться 5 раз",                    "Cautious",               "Save 5 times"},
        {"saves_25",       "Привычка к костру",     "Сохраниться 25 раз",                   "Bonfire Habit",          "Save 25 times"},
        {"saves_50",       "Хранитель пламени",     "Сохраниться 50 раз",                   "Keeper of the Flame",    "Save 50 times"},
        {"hp_500",         "Крепкое тело I",        "Достичь 500 макс. HP",                 "Sturdy Body I",          "Reach 500 Max HP"},
        {"hp_1500",        "Крепкое тело II",       "Достичь 1 500 макс. HP",               "Sturdy Body II",         "Reach 1,500 Max HP"},
        {"hp_5000",        "Титаническая плоть",    "Достичь 5 000 макс. HP",               "Titanic Flesh",          "Reach 5,000 Max HP"},
        {"mp_200",         "Тайное знание I",       "Достичь 200 макс. MP",                 "Arcane Lore I",          "Reach 200 Max MP"},
        {"mp_500",         "Тайное знание II",      "Достичь 500 макс. MP",                 "Arcane Lore II",         "Reach 500 Max MP"},
        {"atk_100",        "Сокрушитель I",         "Достичь 100 силы атаки",               "Crusher I",              "Reach 100 ATK"},
        {"atk_300",        "Сокрушитель II",        "Достичь 300 силы атаки",               "Crusher II",             "Reach 300 ATK"},
        {"atk_700",        "Клинок рока",           "Достичь 700 силы атаки",               "Blade of Doom",          "Reach 700 ATK"},
        {"def_100",        "Бастион I",             "Достичь 100 защиты",                   "Bastion I",              "Reach 100 DEF"},
        {"def_300",        "Бастион II",            "Достичь 300 защиты",                   "Bastion II",             "Reach 300 DEF"},
        {"mat_100",        "Чародей I",             "Достичь 100 маг. атаки",               "Sorcerer I",             "Reach 100 MAT"},
        {"mat_300",        "Чародей II",            "Достичь 300 маг. атаки",               "Sorcerer II",            "Reach 300 MAT"},
        {"agi_100",        "Тень",                  "Достичь 100 ловкости",                 "Shadow",                 "Reach 100 AGI"},
        {"luk_100",        "Любимец судьбы",        "Достичь 100 удачи",                    "Fortune's Favorite",     "Reach 100 LUK"},
        {"skills_10",      "Ученик",                "Изучить 10 навыков",                   "Apprentice",             "Learn 10 skills"},
        {"skills_25",      "Магистр",               "Изучить 25 навыков",                   "Magister",               "Learn 25 skills"},
        {"skills_50",      "Всезнающий",            "Изучить 50 навыков",                   "Omniscient",             "Learn 50 skills"},
        {"rich_equip",     "Полная экипировка",     "Заполнить все слоты экипировки",       "Fully Equipped",         "Fill all equipment slots"},
        {"deep_explore",   "Забытые тропы",         "Посетить 10 разных локаций",           "Forgotten Paths",        "Visit 10 different areas"},
        {"world_walker",   "Знаток королевства",    "Посетить 25 разных локаций",           "Realm Walker",           "Visit 25 different areas"},
        {"cartographer",   "Картограф тумана",      "Посетить 50 разных локаций",           "Fog Cartographer",       "Visit 50 different areas"},
        {"true_hunter",    "Властелин Black Souls", "Открыть 50 других достижений",         "Master of Black Souls",  "Unlock 50 other achievements"}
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

    private static void attachPress(View v)
    {
        v.setOnTouchListener((view, ev) -> {
            int a = ev.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN)
                view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).start();
            else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL)
                view.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
            return false;
        });
    }

    private static TextView pillBtn(Context ctx, String label, boolean primary, View.OnClickListener l)
    {
        TextView b = txt(ctx, label, 13, primary ? ON_MILK : MILK_PRIMARY, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(pillBg(ctx, primary ? MILK_PRIMARY : BG_TONAL, primary ? 0 : STROKE_SUBTLE, 20, true));
        b.setPadding(dp(ctx, 18), dp(ctx, 10), dp(ctx, 18), dp(ctx, 10));
        b.setClickable(true);
        attachPress(b);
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
        content.setAlpha(0f);
        content.setScaleX(0.93f);
        content.setScaleY(0.93f);
        content.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180).start();
        return d;
    }

    public static void showMessage(Context ctx, String title, String message, String okLabel)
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
        boolean en = BsPrefs.isEn(ctx);
        JSONObject unlocked = readAchievements(ctx);
        int got = 0;
        for (String[] row : ACH_LIST)
            if (unlocked.optBoolean(row[0], false)) got++;

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(pillBg(ctx, BG_CARD, STROKE_SUBTLE, 28, false));
        int p = dp(ctx, 20);
        root.setPadding(p, dp(ctx, 18), p, dp(ctx, 16));

        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.addView(txt(ctx, en ? "Achievements" : "Достижения", 19, MILK_PRIMARY, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView countBadge = txt(ctx, got + " / " + ACH_LIST.length, 12, ON_MILK, true);
        countBadge.setBackground(pillBg(ctx, MILK_PRIMARY, 0, 100, false));
        countBadge.setPadding(dp(ctx, 12), dp(ctx, 4), dp(ctx, 12), dp(ctx, 4));
        hdr.addView(countBadge);
        root.addView(hdr);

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

        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);

        for (String[] row : ACH_LIST) {
            boolean ok = unlocked.optBoolean(row[0], false);
            String name = en ? row[3] : row[1];
            String desc = en ? row[4] : row[2];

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

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);

        final Dialog d = createBase(ctx, root, 440);
        TextView btnReset = pillBtn(ctx, en ? "Reset" : "Сбросить", false, v -> {
            d.dismiss();
            showConfirm(ctx,
                en ? "Reset achievements?" : "Сбросить достижения?",
                en ? "All progress across 65 achievements will be cleared." : "Весь прогресс по 65 достижениям будет очищен.",
                en ? "Cancel" : "Отмена",
                en ? "Reset" : "Сбросить",
                () -> {
                    achievementsFile(ctx).delete();
                    if (onReset != null) onReset.run();
                });
        });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.rightMargin = dp(ctx, 10);
        actions.addView(btnReset, rlp);

        actions.addView(pillBtn(ctx, en ? "Close" : "Закрыть", true, v -> d.dismiss()));
        root.addView(actions);
        d.show();
    }
}
