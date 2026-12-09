package com.hatkid.mkxpz.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Top-aligned monochrome drawer (porcelain white & velvet black) for Black Souls port.
 */
public class SideDrawer extends FrameLayout
{
    private static final int COLOR_BG       = 0xFFDDD8CE; // нежно-белый / фарфоровый
    private static final int COLOR_HEADER   = 0xFF141414; // бархатно-чёрный
    private static final int COLOR_TEXT     = 0xFF141414; // глубокий чёрный
    private static final int COLOR_SUBTITLE = 0xFFA8A298; // мягкий серый в шапке
    private static final int COLOR_SECTION  = 0xFF5A554E; // графитовый для заголовков секций
    private static final int COLOR_DIVIDER  = 0x22000000; // тонкий разделитель
    private static final int COLOR_BORDER   = 0xFF141414; // контур панели

    private final View scrim;
    private final LinearLayout panel;
    private final LinearLayout items;
    private boolean open;

    public SideDrawer(Context ctx)
    {
        super(ctx);
        setClickable(false);

        scrim = new View(ctx);
        scrim.setBackgroundColor(0xA6000000);
        scrim.setVisibility(GONE);
        scrim.setOnClickListener(v -> close());
        addView(scrim, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        panel = new LinearLayout(ctx);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);

        float r = Ui.dp(ctx, 18);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_BG);
        bg.setStroke(Ui.dp(ctx, 1), COLOR_BORDER);
        bg.setCornerRadii(new float[] { 0f, 0f, 0f, 0f, r, r, r, r });
        panel.setBackground(bg);

        if (Build.VERSION.SDK_INT >= 21) {
            panel.setElevation(Ui.dp(ctx, 16));
            panel.setClipToOutline(true);
        }

        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        items = new LinearLayout(ctx);
        items.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(items, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        panel.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Аккуратная нижняя полоска-ручка для закрытия шторки
        View handle = new View(ctx);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(0x44141414);
        handleBg.setCornerRadius(Ui.dp(ctx, 2));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(Ui.dp(ctx, 42), Ui.dp(ctx, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = Ui.dp(ctx, 6);
        hlp.bottomMargin = Ui.dp(ctx, 8);
        handle.setOnClickListener(v -> close());
        panel.addView(handle, hlp);

        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
        int width = Math.min(Ui.dp(ctx, 420), (int) (screenW * 0.86f));
        int maxHeight = (int) (screenH * 0.86f);

        LayoutParams lp = new LayoutParams(width, maxHeight, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        addView(panel, lp);
        panel.setVisibility(INVISIBLE);
    }

    public void addHeader(String title, String subtitle)
    {
        Context ctx = getContext();
        LinearLayout h = new LinearLayout(ctx);
        h.setOrientation(LinearLayout.VERTICAL);
        h.setBackgroundColor(COLOR_HEADER);
        int p = Ui.dp(ctx, 20);
        h.setPadding(p, Ui.dp(ctx, 18), p, Ui.dp(ctx, 16));

        TextView t = Ui.text(ctx, title, 20, COLOR_BG);
        h.addView(t);

        if (subtitle != null) {
            TextView s = Ui.text(ctx, subtitle, 12, COLOR_SUBTITLE);
            s.setPadding(0, Ui.dp(ctx, 4), 0, 0);
            h.addView(s);
        }
        items.addView(h);
    }

    public void addSection(String title)
    {
        Context ctx = getContext();
        View div = new View(ctx);
        div.setBackgroundColor(COLOR_DIVIDER);
        items.addView(div, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(ctx, 1))));

        TextView t = Ui.text(ctx, title.toUpperCase(), 11, COLOR_SECTION);
        t.setPadding(Ui.dp(ctx, 20), Ui.dp(ctx, 10), Ui.dp(ctx, 20), Ui.dp(ctx, 4));
        items.addView(t);
    }

    public View addItem(int icon, String label, Runnable action)
    {
        Context ctx = getContext();
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(ctx, 46));
        row.setPadding(Ui.dp(ctx, 20), 0, Ui.dp(ctx, 18), 0);
        row.setBackgroundResource(com.hatkid.mkxpz.R.drawable.ripple_rect);

        ImageView iv = new ImageView(ctx);
        if (icon != 0) {
            iv.setImageResource(icon);
            iv.setColorFilter(COLOR_TEXT, PorterDuff.Mode.SRC_IN);
        }
        row.addView(iv, new LinearLayout.LayoutParams(Ui.dp(ctx, 22), Ui.dp(ctx, 22)));

        TextView tv = Ui.text(ctx, label, 15, COLOR_TEXT);
        tv.setPadding(Ui.dp(ctx, 18), 0, 0, 0);
        row.addView(tv);

        row.setOnClickListener(v -> {
            close();
            action.run();
        });
        items.addView(row);
        return row;
    }

    public void clearItems()
    {
        items.removeAllViews();
    }

    public boolean isOpen()
    {
        return open;
    }

    public void toggle()
    {
        if (open) close(); else open();
    }

    private int slideDistance()
    {
        int h = panel.getHeight();
        if (h <= 0) {
            h = panel.getLayoutParams().height;
        }
        if (h <= 0) {
            h = (int) (getContext().getResources().getDisplayMetrics().heightPixels * 0.86f);
        }
        return h + Ui.dp(getContext(), 24);
    }

    public void open()
    {
        if (open)
            return;
        open = true;
        bringToFront();
        scrim.setVisibility(VISIBLE);
        scrim.setAlpha(0f);
        scrim.animate().alpha(1f).setDuration(180).start();

        panel.setVisibility(VISIBLE);
        panel.setTranslationY(-slideDistance());
        panel.animate().translationY(0f).setDuration(220).start();
    }

    public void close()
    {
        if (!open)
            return;
        open = false;
        scrim.animate().alpha(0f).setDuration(160)
            .withEndAction(() -> scrim.setVisibility(GONE)).start();
        panel.animate().translationY(-slideDistance()).setDuration(190)
            .withEndAction(() -> panel.setVisibility(INVISIBLE)).start();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev)
    {
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev)
    {
        return open && super.onTouchEvent(ev);
    }
}
