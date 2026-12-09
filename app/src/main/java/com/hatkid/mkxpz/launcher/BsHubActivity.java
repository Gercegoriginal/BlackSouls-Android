package com.hatkid.mkxpz.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.hatkid.mkxpz.AppPaths;
import com.hatkid.mkxpz.MainActivity;
import com.hatkid.mkxpz.Prefs;
import com.hatkid.mkxpz.Storage;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

/**
 * Material Design 3 launcher hub for the Black Souls Android port by Gerceg.
 */
public class BsHubActivity extends Activity
{
    private static final int BG_SURFACE     = 0xFF121110;
    private static final int BG_CARD        = 0xFF1D1C1A;
    private static final int BG_TONAL       = 0xFF2A2825;
    private static final int STROKE_SUBTLE  = 0xFF33302C;
    private static final int MILK_PRIMARY   = 0xFFDDD8CE;
    private static final int ON_MILK        = 0xFF141414;
    private static final int TEXT_PRIMARY   = 0xFFEAE5DC;
    private static final int TEXT_SECONDARY = 0xFF9E988E;

    private static final int TOTAL_ACH = 65;

    private GameInfo mGame;
    private TextView mStatusView;
    private TextView mPlayBtn;
    private TextView mAspectBadge;
    private TextView mControlBadge;
    private TextView mFpsBadge;
    private TextView mAchCountBadge;
    private View mAchProgressFill;
    private View mAchProgressTrack;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        styleWindow();
        buildUi();
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        refreshState();
    }

    private void styleWindow()
    {
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 21) {
            w.setStatusBarColor(BG_SURFACE);
            w.setNavigationBarColor(BG_SURFACE);
        }
    }

    private int dp(int v)
    {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private Drawable surfaceDrawable(int fillColor, int strokeColor, int radiusDp, boolean ripple)
    {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0)
            bg.setStroke(Math.max(1, dp(1)), strokeColor);
        if (ripple && Build.VERSION.SDK_INT >= 21) {
            int rColor = (fillColor == MILK_PRIMARY) ? 0x33141414 : 0x26DDD8CE;
            return new RippleDrawable(ColorStateList.valueOf(rColor), bg, null);
        }
        return bg;
    }

    private TextView label(String text, float sp, int color, boolean bold)
    {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private LinearLayout card(int radiusDp)
    {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(surfaceDrawable(BG_CARD, STROKE_SUBTLE, radiusDp, false));
        int p = dp(20);
        box.setPadding(p, p, p, p);
        if (Build.VERSION.SDK_INT >= 21)
            box.setElevation(dp(2));
        return box;
    }

    private void buildUi()
    {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG_SURFACE);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int side = dp(18);
        root.setPadding(side, dp(22), side, dp(28));
        if (Build.VERSION.SDK_INT >= 21) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                v.setPadding(
                    side + insets.getSystemWindowInsetLeft(),
                    dp(18) + insets.getSystemWindowInsetTop(),
                    side + insets.getSystemWindowInsetRight(),
                    dp(24) + insets.getSystemWindowInsetBottom()
                );
                return insets;
            });
        }
        scroll.addView(root, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Hero Card
        LinearLayout hero = card(28);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(14);

        TextView tag = label("ANDROID PORT  •  MKXP-Z", 11, ON_MILK, true);
        tag.setBackground(surfaceDrawable(MILK_PRIMARY, 0, 100, false));
        tag.setPadding(dp(12), dp(4), dp(12), dp(4));
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tagLp.bottomMargin = dp(14);
        hero.addView(tag, tagLp);

        TextView title = label("BLACK SOULS", 30, MILK_PRIMARY, true);
        if (Build.VERSION.SDK_INT >= 21)
            title.setLetterSpacing(0.06f);
        hero.addView(title);

        TextView sub = label("Тёмная сказка  •  Порт разработал: Gerceg", 13, TEXT_SECONDARY, false);
        sub.setPadding(0, dp(4), 0, dp(14));
        hero.addView(sub);

        mStatusView = label("Поиск файлов игры...", 12, TEXT_SECONDARY, false);
        mStatusView.setPadding(0, 0, 0, dp(18));
        hero.addView(mStatusView);

        mPlayBtn = label("▶   ИГРАТЬ", 16, ON_MILK, true);
        mPlayBtn.setGravity(Gravity.CENTER);
        mPlayBtn.setBackground(surfaceDrawable(MILK_PRIMARY, 0, 28, true));
        mPlayBtn.setClickable(true);
        mPlayBtn.setOnClickListener(v -> launchGame());
        if (Build.VERSION.SDK_INT >= 21) {
            mPlayBtn.setLetterSpacing(0.05f);
            mPlayBtn.setElevation(dp(4));
        }
        hero.addView(mPlayBtn, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));

        root.addView(hero, heroLp);

        // 2. Quick Settings Card
        LinearLayout settings = card(24);
        LinearLayout.LayoutParams setLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        setLp.bottomMargin = dp(14);

        TextView setTitle = label("БЫСТРЫЕ НАСТРОЙКИ", 11, TEXT_SECONDARY, true);
        if (Build.VERSION.SDK_INT >= 21) setTitle.setLetterSpacing(0.08f);
        setTitle.setPadding(0, 0, 0, dp(10));
        settings.addView(setTitle);

        mAspectBadge = addSettingRow(settings, "Формат экрана", "Растягивание без чёрных полос", () -> {
            SharedPreferences sp = getSharedPreferences("bs_port_prefs", MODE_PRIVATE);
            boolean next = !sp.getBoolean("widescreen_16_9", true);
            sp.edit().putBoolean("widescreen_16_9", next).apply();
            writeWideFlag(next);
            refreshState();
        });
        addDivider(settings);

        mControlBadge = addSettingRow(settings, "Сенсорное управление", "Свободный стик или классическая крестовина", () -> {
            SharedPreferences sp = getSharedPreferences("bs_port_prefs", MODE_PRIVATE);
            boolean next = !sp.getBoolean("stick_mode", true);
            sp.edit().putBoolean("stick_mode", next).apply();
            refreshState();
        });
        addDivider(settings);

        mFpsBadge = addSettingRow(settings, "Счётчик FPS", "Показывать частоту кадров в углу экрана", () -> {
            boolean next = !Prefs.get(this).getBoolean("show_fps", false);
            Prefs.get(this).edit().putBoolean("show_fps", next).apply();
            refreshState();
        });

        root.addView(settings, setLp);

        // 3. Achievements Card
        LinearLayout ach = card(24);
        ach.setBackground(surfaceDrawable(BG_CARD, STROKE_SUBTLE, 24, true));
        ach.setClickable(true);
        ach.setOnClickListener(v -> showAchievementsInfo());
        LinearLayout.LayoutParams achLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        achLp.bottomMargin = dp(14);

        LinearLayout achHeader = new LinearLayout(this);
        achHeader.setOrientation(LinearLayout.HORIZONTAL);
        achHeader.setGravity(Gravity.CENTER_VERTICAL);

        TextView achTitle = label("ДОСТИЖЕНИЯ", 11, TEXT_SECONDARY, true);
        if (Build.VERSION.SDK_INT >= 21) achTitle.setLetterSpacing(0.08f);
        achHeader.addView(achTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        mAchCountBadge = label("0 / 65", 12, MILK_PRIMARY, true);
        mAchCountBadge.setBackground(surfaceDrawable(BG_TONAL, STROKE_SUBTLE, 100, false));
        mAchCountBadge.setPadding(dp(12), dp(4), dp(12), dp(4));
        achHeader.addView(mAchCountBadge);
        ach.addView(achHeader);

        FrameLayout track = new FrameLayout(this);
        track.setBackground(surfaceDrawable(BG_TONAL, 0, 100, false));
        mAchProgressTrack = track;
        mAchProgressFill = new View(this);
        mAchProgressFill.setBackground(surfaceDrawable(MILK_PRIMARY, 0, 100, false));
        track.addView(mAchProgressFill, new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        trackLp.topMargin = dp(14);
        trackLp.bottomMargin = dp(8);
        ach.addView(track, trackLp);

        ach.addView(label("Офлайн-прогресс • Нажми для управления", 12, TEXT_SECONDARY, false));
        root.addView(ach, achLp);

        // 4. Bottom Tonal Actions Row
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        TextView btnImport = makeTonalButton("Импорт / Файлы", v ->
            startActivity(new Intent(this, LauncherActivity.class)));
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(48), 1f);
        b1.rightMargin = dp(8);
        row.addView(btnImport, b1);

        TextView btnAbout = makeTonalButton("О порте", v -> showAboutDialog());
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, dp(48), 1f);
        b2.leftMargin = dp(8);
        row.addView(btnAbout, b2);

        root.addView(row);
        setContentView(scroll);
    }

    private TextView makeTonalButton(String text, View.OnClickListener l)
    {
        TextView btn = label(text, 14, MILK_PRIMARY, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(surfaceDrawable(BG_TONAL, STROKE_SUBTLE, 24, true));
        btn.setClickable(true);
        btn.setOnClickListener(l);
        return btn;
    }

    private TextView addSettingRow(LinearLayout parent, String title, String desc, Runnable onClick)
    {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(10), dp(4), dp(10));
        row.setBackground(surfaceDrawable(0x00000000, 0, 14, true));
        row.setClickable(true);
        row.setOnClickListener(v -> onClick.run());

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(label(title, 15, TEXT_PRIMARY, true));
        TextView d = label(desc, 12, TEXT_SECONDARY, false);
        d.setPadding(0, dp(2), dp(8), 0);
        col.addView(d);
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView badge = label("", 12, ON_MILK, true);
        badge.setBackground(surfaceDrawable(MILK_PRIMARY, 0, 100, false));
        badge.setPadding(dp(12), dp(6), dp(12), dp(6));
        row.addView(badge);

        parent.addView(row, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return badge;
    }

    private void addDivider(LinearLayout parent)
    {
        View div = new View(this);
        div.setBackgroundColor(0x22DDD8CE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        lp.topMargin = dp(2);
        lp.bottomMargin = dp(2);
        parent.addView(div, lp);
    }

    private void refreshState()
    {
        // Detect Black Souls
        List<GameInfo> games = GameLibrary.scan(this, true);
        mGame = null;
        for (GameInfo g : games) {
            if (g.title != null && g.title.toLowerCase().contains("black") && g.title.toLowerCase().contains("soul")) {
                mGame = g;
                break;
            }
        }
        if (mGame == null && !games.isEmpty())
            mGame = games.get(0);

        if (mGame != null) {
            mStatusView.setText("Готово к запуску  •  " + mGame.title);
            mPlayBtn.setText("▶   ИГРАТЬ");
        } else {
            mStatusView.setText("Файлы игры не найдены — выбери папку через «Импорт / Файлы»");
            mPlayBtn.setText("ВЫБРАТЬ ИГРУ");
        }

        SharedPreferences sp = getSharedPreferences("bs_port_prefs", MODE_PRIVATE);
        boolean wide = sp.getBoolean("widescreen_16_9", true);
        boolean stick = sp.getBoolean("stick_mode", true);
        boolean fps = Prefs.get(this).getBoolean("show_fps", false);

        mAspectBadge.setText(wide ? "16:9" : "4:3");
        mControlBadge.setText(stick ? "Стик" : "Крест");
        mFpsBadge.setText(fps ? "Вкл" : "Выкл");
        mFpsBadge.setBackground(surfaceDrawable(fps ? MILK_PRIMARY : BG_TONAL, STROKE_SUBTLE, 100, false));
        mFpsBadge.setTextColor(fps ? ON_MILK : TEXT_SECONDARY);

        int unlocked = countUnlockedAchievements();
        mAchCountBadge.setText(unlocked + " / " + TOTAL_ACH);
        final int u = unlocked;
        mAchProgressTrack.post(() -> {
            int w = mAchProgressTrack.getWidth();
            if (w > 0) {
                ViewGroup.LayoutParams lp = mAchProgressFill.getLayoutParams();
                lp.width = (int) (w * Math.min(1f, u / (float) TOTAL_ACH));
                mAchProgressFill.setLayoutParams(lp);
            }
        });
    }

    private void launchGame()
    {
        if (mGame == null) {
            startActivity(new Intent(this, LauncherActivity.class));
            return;
        }
        if (mGame.source == GameInfo.Source.TRADITIONAL && !Storage.hasAccess(this)) {
            Storage.request(this);
            return;
        }
        Intent i = new Intent(this, MainActivity.class);
        i.putExtra(MainActivity.EXTRA_GAME_PATH, mGame.dir.getAbsolutePath());
        i.putExtra(MainActivity.EXTRA_GAME_TITLE, mGame.title);
        i.putExtra(MainActivity.EXTRA_GAME_ID, mGame.id());
        i.putExtra(MainActivity.EXTRA_RGSS, mGame.rgssVersion);
        i.putExtra(MainActivity.EXTRA_ONESHOT, mGame.isOneShot);
        if (mGame.scriptsOverride != null)
            i.putExtra(MainActivity.EXTRA_SCRIPTS, mGame.scriptsOverride);
        startActivity(i);
    }

    private void writeWideFlag(boolean wide)
    {
        try (FileOutputStream fos = new FileOutputStream(new File(AppPaths.runtime(this), "bs_wide.txt"))) {
            fos.write(wide ? "1".getBytes("UTF-8") : "0".getBytes("UTF-8"));
        } catch (Exception ignored) {}
    }

    private File achievementsFile()
    {
        return new File(AppPaths.runtime(this), "bs_achievements.json");
    }

    private int countUnlockedAchievements()
    {
        try {
            File f = achievementsFile();
            if (!f.isFile()) return 0;
            try (InputStream in = new FileInputStream(f)) {
                byte[] b = new byte[(int) f.length()];
                int n = 0;
                while (n < b.length) {
                    int r = in.read(b, n, b.length - n);
                    if (r < 0) break;
                    n += r;
                }
                return new JSONObject(new String(b, 0, n, "UTF-8")).length();
            }
        } catch (Exception e) {
            return 0;
        }
    }

    private void showAchievementsInfo()
    {
        int got = countUnlockedAchievements();
        new AlertDialog.Builder(this)
            .setTitle("Достижения (" + got + " / " + TOTAL_ACH + ")")
            .setMessage("Полный список всех 65 достижений доступен в верхнем меню во время игры.\n\nПри получении нового достижения появляется всплывающее уведомление.")
            .setNeutralButton("Сбросить", (d, w) -> {
                achievementsFile().delete();
                refreshState();
                Toast.makeText(this, "Прогресс достижений сброшен", Toast.LENGTH_SHORT).show();
            })
            .setPositiveButton("Закрыть", null)
            .show();
    }

    private void showAboutDialog()
    {
        new AlertDialog.Builder(this)
            .setTitle("Black Souls — Android Port")
            .setMessage("Порт разработал: Gerceg\n\nДвижок: mkxp-z (RPG Maker VX Ace)\nОсобенности:\n• Верхнее монохромное меню\n• Подвижный стик и крестовина\n• Экран 16:9 / 4:3 на лету\n• Английский и русский ввод имени\n• 65 офлайн-достижений с уведомлениями")
            .setPositiveButton("ОК", null)
            .show();
    }
}
