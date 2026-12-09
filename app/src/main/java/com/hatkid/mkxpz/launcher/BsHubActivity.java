package com.hatkid.mkxpz.launcher;

import android.app.Activity;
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
import com.hatkid.mkxpz.ui.BsDialogs;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/**
 * Material Design 3 launcher hub for the Black Souls Android port by Gerceg (RU / EN).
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
    private static final int TOTAL_ACH      = 65;

    private GameInfo mGame;
    private TextView mStatusView;
    private TextView mPlayBtn;
    private TextView mAspectBadge;
    private TextView mControlBadge;
    private TextView mFpsBadge;
    private TextView mLangBadge;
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
        buildUi();
        refreshState();
    }

    private boolean isEn()
    {
        return "en".equals(getSharedPreferences("bs_port_prefs", MODE_PRIVATE).getString("lang", "ru"));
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
        boolean en = isEn();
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

        TextView tag = label("ANDROID PORT  •  GERCEG", 11, ON_MILK, true);
        tag.setBackground(surfaceDrawable(MILK_PRIMARY, 0, 100, false));
        tag.setPadding(dp(12), dp(4), dp(12), dp(4));
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tagLp.bottomMargin = dp(14);
        hero.addView(tag, tagLp);

        TextView title = label("BLACK SOULS", 30, MILK_PRIMARY, true);
        if (Build.VERSION.SDK_INT >= 21) title.setLetterSpacing(0.06f);
        hero.addView(title);

        TextView sub = label(
            en ? "Dark Fairy Tale  •  Port by Gerceg" : "Тёмная сказка  •  Порт разработал: Gerceg",
            13, TEXT_SECONDARY, false);
        sub.setPadding(0, dp(4), 0, dp(14));
        hero.addView(sub);

        mStatusView = label(en ? "Scanning game files..." : "Поиск файлов игры...", 12, TEXT_SECONDARY, false);
        mStatusView.setPadding(0, 0, 0, dp(18));
        hero.addView(mStatusView);

        mPlayBtn = label(en ? "▶   PLAY" : "▶   ИГРАТЬ", 16, ON_MILK, true);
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

        TextView setTitle = label(en ? "QUICK SETTINGS" : "БЫСТРЫЕ НАСТРОЙКИ", 11, TEXT_SECONDARY, true);
        if (Build.VERSION.SDK_INT >= 21) setTitle.setLetterSpacing(0.08f);
        setTitle.setPadding(0, 0, 0, dp(10));
        settings.addView(setTitle);

        mAspectBadge = addSettingRow(settings,
            en ? "Screen Ratio" : "Формат экрана",
            en ? "16:10 balanced, 4:3 original or Fullscreen" : "16:10 умеренный, 4:3 оригинал или Полный",
            () -> {
                SharedPreferences sp = getSharedPreferences("bs_port_prefs", MODE_PRIVATE);
                int next = (sp.getInt("aspect_mode", 0) + 1) % 3;
                sp.edit().putInt("aspect_mode", next).apply();
                refreshState();
            });
        addDivider(settings);

        mControlBadge = addSettingRow(settings,
            en ? "Touch Controls" : "Сенсорное управление",
            en ? "Movable joystick or 4-way D-pad" : "Свободный стик или раздельная крестовина",
            () -> {
                SharedPreferences sp = getSharedPreferences("bs_port_prefs", MODE_PRIVATE);
                boolean next = !sp.getBoolean("stick_mode", true);
                sp.edit().putBoolean("stick_mode", next).apply();
                refreshState();
            });
        addDivider(settings);

        mFpsBadge = addSettingRow(settings,
            en ? "FPS Counter" : "Счётчик FPS",
            en ? "Show frame rate in the corner" : "Показывать частоту кадров в углу экрана",
            () -> {
                boolean next = !Prefs.get(this).getBoolean("show_fps", false);
                Prefs.get(this).edit().putBoolean("show_fps", next).apply();
                refreshState();
            });
        addDivider(settings);

        mLangBadge = addSettingRow(settings,
            en ? "Language" : "Язык интерфейса",
            en ? "Launcher, menu, buttons and achievements" : "Лаунчер, меню, кнопки и достижения",
            () -> {
                SharedPreferences sp = getSharedPreferences("bs_port_prefs", MODE_PRIVATE);
                boolean nextEn = !isEn();
                sp.edit().putString("lang", nextEn ? "en" : "ru").putBoolean("ru_buttons", !nextEn).apply();
                buildUi();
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

        TextView achTitle = label(en ? "ACHIEVEMENTS" : "ДОСТИЖЕНИЯ", 11, TEXT_SECONDARY, true);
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

        ach.addView(label(
            en ? "Offline progress • Tap to view list" : "Офлайн-прогресс • Нажми, чтобы открыть список",
            12, TEXT_SECONDARY, false));
        root.addView(ach, achLp);

        // 4. Bottom Tonal Actions Row
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        TextView btnAch = makeTonalButton(en ? "Achievements" : "Достижения", v -> showAchievementsInfo());
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(48), 1f);
        b1.rightMargin = dp(8);
        row.addView(btnAch, b1);

        TextView btnAbout = makeTonalButton(en ? "About Port" : "О порте", v -> showAboutDialog());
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
        boolean en = isEn();
        List<GameInfo> games = GameLibrary.scan(this, true);
        mGame = null;
        for (GameInfo g : games) {
            if (g.title != null && g.title.toLowerCase().contains("black") && g.title.toLowerCase().contains("soul")) {
                mGame = g;
                break;
            }
        }
        if (mGame == null && !games.isEmpty()) mGame = games.get(0);

        if (mGame != null) {
            mStatusView.setText((en ? "Ready to play  •  " : "Готово к запуску  •  ") + mGame.title);
            mPlayBtn.setText(en ? "▶   PLAY" : "▶   ИГРАТЬ");
        } else {
            mStatusView.setText(en ? "Game files not found" : "Файлы игры не найдены");
            mPlayBtn.setText(en ? "SELECT GAME" : "ВЫБРАТЬ ИГРУ");
        }

        SharedPreferences sp = getSharedPreferences("bs_port_prefs", MODE_PRIVATE);
        int mode = sp.getInt("aspect_mode", 0);
        boolean stick = sp.getBoolean("stick_mode", true);
        boolean fps = Prefs.get(this).getBoolean("show_fps", false);

        mAspectBadge.setText(mode == 0 ? "16:10" : mode == 1 ? "4:3" : (en ? "Full" : "Полн."));
        mControlBadge.setText(en ? (stick ? "Stick" : "D-Pad") : (stick ? "Стик" : "Крест"));
        mFpsBadge.setText(en ? (fps ? "On" : "Off") : (fps ? "Вкл" : "Выкл"));
        mFpsBadge.setBackground(surfaceDrawable(fps ? MILK_PRIMARY : BG_TONAL, STROKE_SUBTLE, 100, false));
        mFpsBadge.setTextColor(fps ? ON_MILK : TEXT_SECONDARY);
        mLangBadge.setText(en ? "EN" : "RU");

        int unlocked = BsDialogs.readAchievements(this).length();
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

    private void showAchievementsInfo()
    {
        boolean en = isEn();
        BsDialogs.showAchievements(this, () -> {
            refreshState();
            Toast.makeText(this, en ? "Achievements reset" : "Прогресс достижений сброшен", Toast.LENGTH_SHORT).show();
        });
    }

    private void showAboutDialog()
    {
        boolean en = isEn();
        BsDialogs.showMessage(
            this,
            "Black Souls — Android Port",
            en
                ? "Port developed by: Gerceg\n\nEngine base: mkxp-z\n\n• Top dark Material 3 menu\n• Movable joystick & 4-way D-pad\n• Balanced 16:10 / 4:3 / Fullscreen\n• English & Russian name input\n• 65 offline achievements with popups"
                : "Порт разработал: Gerceg\n\nОснова: движок mkxp-z\n\n• Верхнее тёмное Material 3 меню\n• Подвижный стик и раздельная крестовина\n• Экран 16:10 / 4:3 / Полный на лету\n• Английский и русский ввод имени\n• 65 офлайн-достижений со всплывающими уведомлениями",
            en ? "Close" : "Закрыть"
        );
    }
}
