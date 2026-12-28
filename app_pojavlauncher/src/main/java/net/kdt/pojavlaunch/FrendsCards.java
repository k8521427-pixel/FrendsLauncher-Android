package net.kdt.pojavlaunch;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;

import net.kdt.pojavlaunch.fragments.ProfileTypeSelectFragment;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;

/**
 * FrendsLauncher main screen: modpack cards like the PC launcher design.
 * Rows of large cards with a category pill, version and loader chips and a
 * yellow "selected" state. The selected pack name is shown in the bottom
 * panel above the play button.
 */
public final class FrendsCards {
    private static final String PREF_SELECTED = "frends_selected_pack";

    // category, name, version, loader, gradient start, gradient end
    private static final String[][][] ROWS = {
            {
                    {"Популярные", "Adrenaline", "1.21.1", "Fabric", "#123B2A", "#0B1F16"},
                    {"Популярные", "Fabulously Optimized", "1.21.1", "Forge", "#7FB2E5", "#3E6FA3"},
                    {"Популярные", "Remarkably Optimized", "1.21.1", "Fabric", "#E8B4C8", "#8A5A7A"},
            },
            {
                    {"Оптимизация", "Simply Optimized", "1.21.1", "Fabric", "#2B2B30", "#101014"},
                    {"Оптимизация", "Sodium Boost", "1.21.1", "Forge", "#8FD0F2", "#4E9B47"},
                    {"Оптимизация", "Better Minecraft", "1.21.1", "Fabric", "#3A2A6B", "#17102E"},
            },
            {
                    {"Приключения", "Medieval MC", "1.21.1", "Fabric", "#6B5320", "#2E2410"},
                    {"Приключения", "RLCraft Pocket", "1.21.1", "Forge", "#A8C686", "#5A7A3A"},
                    {"Приключения", "DawnCraft", "1.21.1", "Fabric", "#D97B3F", "#7A3A1A"},
            },
            {
                    {"Сообщество", "Create World", "1.21.1", "Fabric", "#7AC74F", "#3E7A2A"},
                    {"Сообщество", "Pixelmon", "1.21.1", "Forge", "#F2C94C", "#E07B39"},
                    {"Сообщество", "SkyFactory", "1.21.1", "Forge", "#5B4A8A", "#2A1F4A"},
            },
    };

    private FrendsCards() {
    }

    private static int dp(Context ctx, float value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                ctx.getResources().getDisplayMetrics());
    }

    private static GradientDrawable rounded(int[] colors, float radiusDp, Context ctx,
                                            int strokeColor, int strokeDp) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        d.setCornerRadius(dp(ctx, radiusDp));
        if (strokeDp > 0) d.setStroke(dp(ctx, strokeDp), strokeColor);
        return d;
    }

    private static TextView text(Context ctx, String value, float sizeSp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(value);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    public static void build(View root) {
        Context ctx = root.getContext();
        LinearLayout container = root.findViewById(R.id.frends_cards_container);
        if (container == null) return;
        container.removeAllViews();

        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        String selected = prefs.getString(PREF_SELECTED, "Adrenaline");

        // Section header: СБОРКИ ... Все >
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(ctx, 16), dp(ctx, 18), dp(ctx, 16), dp(ctx, 10));
        TextView title = text(ctx, ctx.getString(R.string.frends_packs), 22, Color.WHITE, true);
        title.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);
        header.addView(text(ctx, ctx.getString(R.string.frends_all) + "  ›", 16,
                Color.parseColor("#AAB4D6"), false));
        container.addView(header);
        if (!hasOwnBuilds()) container.addView(buildEmptyState(root));

        for (int r = 0; r < ROWS.length; r++) {
            if (r == ROWS.length - 1) {
                LinearLayout tabs = new LinearLayout(ctx);
                tabs.setOrientation(LinearLayout.HORIZONTAL);
                tabs.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 10));
                tabs.addView(text(ctx, ctx.getString(R.string.frends_community), 17, Color.WHITE, true));
                tabs.addView(text(ctx, "  |  ", 17, Color.parseColor("#5A6488"), false));
                tabs.addView(text(ctx, ctx.getString(R.string.frends_new), 17,
                        Color.parseColor("#AAB4D6"), false));
                container.addView(tabs);
            }
            container.addView(buildRow(root, ROWS[r], selected));
        }

        TextView subtitle = root.findViewById(R.id.frends_selected_subtitle);
        if (subtitle != null) {
            String[] pack = findPack(selected);
            subtitle.setText(pack[1] + " - " + pack[2] + " • " + pack[3]);
        }
    }


    /** Empty state like the PC launcher: no own builds yet, offer to create one. */
    private static View buildEmptyState(View root) {
        Context ctx = root.getContext();
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(ctx, 24), dp(ctx, 28), dp(ctx, 24), dp(ctx, 28));
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        boxParams.setMargins(dp(ctx, 16), dp(ctx, 4), dp(ctx, 16), dp(ctx, 14));
        box.setLayoutParams(boxParams);
        box.setBackground(rounded(new int[]{Color.parseColor("#141B36"),
                Color.parseColor("#0D1226")}, 24, ctx, Color.parseColor("#2A3358"), 1));

        TextView cube = text(ctx, "▢", 54, Color.parseColor("#8A94B8"), false);
        cube.setGravity(Gravity.CENTER);
        box.addView(cube);
        TextView title = text(ctx, ctx.getString(R.string.frends_no_packs), 24, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        box.addView(title);
        TextView hint = text(ctx, ctx.getString(R.string.frends_no_packs_hint), 15,
                Color.parseColor("#AAB4D6"), false);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(ctx, 6), 0, dp(ctx, 16));
        box.addView(hint);

        TextView create = text(ctx, ctx.getString(R.string.frends_create_pack), 17,
                Color.parseColor("#1A1A1A"), true);
        create.setGravity(Gravity.CENTER);
        create.setPadding(dp(ctx, 26), dp(ctx, 13), dp(ctx, 26), dp(ctx, 13));
        int yellow = Color.parseColor("#FFC93C");
        create.setBackground(rounded(new int[]{yellow, yellow}, 26, ctx, 0, 0));
        create.setOnClickListener(v -> Tools.swapFragment((FragmentActivity) ctx,
                ProfileTypeSelectFragment.class, ProfileTypeSelectFragment.TAG, null));
        box.addView(create);
        return box;
    }

    private static boolean hasOwnBuilds() {
        try {
            LauncherProfiles.load();
            return LauncherProfiles.mainProfileJson != null
                    && LauncherProfiles.mainProfileJson.profiles != null
                    && LauncherProfiles.mainProfileJson.profiles.size() > 1;
        } catch (Exception e) {
            return false;
        }
    }

    private static String[] findPack(String name) {
        for (String[][] row : ROWS)
            for (String[] pack : row)
                if (pack[1].equals(name)) return pack;
        return ROWS[0][0];
    }

    private static View buildRow(View root, String[][] row, String selected) {
        Context ctx = root.getContext();
        HorizontalScrollView scroll = new HorizontalScrollView(ctx);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout line = new LinearLayout(ctx);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setPadding(dp(ctx, 16), dp(ctx, 2), dp(ctx, 16), dp(ctx, 8));
        for (String[] pack : row) line.addView(buildCard(root, pack, pack[1].equals(selected)));
        scroll.addView(line);
        return scroll;
    }

    private static View buildCard(View root, String[] pack, boolean isSelected) {
        Context ctx = root.getContext();
        FrameLayout card = new FrameLayout(ctx);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(dp(ctx, 272), dp(ctx, 300));
        cardParams.setMarginEnd(dp(ctx, 14));
        card.setLayoutParams(cardParams);
        card.setBackground(rounded(
                new int[]{Color.parseColor(pack[4]), Color.parseColor(pack[5])},
                24, ctx, isSelected ? Color.parseColor("#FFC93C") : Color.parseColor("#2A3358"),
                isSelected ? 3 : 1));
        card.setClipToOutline(true);

        // Category pill, top right
        TextView pill = text(ctx, pack[0], 13, Color.WHITE, false);
        pill.setPadding(dp(ctx, 12), dp(ctx, 5), dp(ctx, 12), dp(ctx, 5));
        pill.setBackground(rounded(new int[]{Color.parseColor("#66000000"),
                Color.parseColor("#66000000")}, 20, ctx, 0, 0));
        FrameLayout.LayoutParams pillParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        pillParams.gravity = Gravity.TOP | Gravity.END;
        pillParams.setMargins(0, dp(ctx, 14), dp(ctx, 14), 0);
        card.addView(pill, pillParams);

        // Bottom translucent plate with title, version and chips
        LinearLayout plate = new LinearLayout(ctx);
        plate.setOrientation(LinearLayout.VERTICAL);
        plate.setPadding(dp(ctx, 16), dp(ctx, 34), dp(ctx, 16), dp(ctx, 14));
        plate.setBackground(rounded(new int[]{Color.TRANSPARENT,
                Color.parseColor("#CC0D1226")}, 24, ctx, 0, 0));
        FrameLayout.LayoutParams plateParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        plateParams.gravity = Gravity.BOTTOM;
        TextView packTitle = text(ctx, pack[1], 20, Color.WHITE, true);
        packTitle.setMaxLines(1);
        packTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        plate.addView(packTitle);
        plate.addView(text(ctx, pack[2] + "  •  " + pack[3], 13,
                Color.parseColor("#D6DBF2"), false));

        LinearLayout chips = new LinearLayout(ctx);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, dp(ctx, 10), 0, 0);
        TextView loader = text(ctx, pack[3], 13, Color.WHITE, false);
        loader.setPadding(dp(ctx, 14), dp(ctx, 6), dp(ctx, 14), dp(ctx, 6));
        loader.setBackground(rounded(new int[]{Color.parseColor("#33000000"),
                Color.parseColor("#33000000")}, 20, ctx, Color.parseColor("#8A94B8"), 1));
        chips.addView(loader);

        TextView select = text(ctx, isSelected ? "✓ Выбрана" : "Выбрать", 13,
                isSelected ? Color.parseColor("#1A1A1A") : Color.WHITE, isSelected);
        select.setPadding(dp(ctx, 16), dp(ctx, 6), dp(ctx, 16), dp(ctx, 6));
        int selectColor = isSelected ? Color.parseColor("#FFC93C") : Color.parseColor("#4A526E");
        select.setBackground(rounded(new int[]{selectColor, selectColor}, 20, ctx, 0, 0));
        LinearLayout.LayoutParams selectParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        selectParams.setMarginStart(dp(ctx, 10));
        chips.addView(select, selectParams);
        plate.addView(chips);
        card.addView(plate, plateParams);

        View.OnClickListener choose = v -> {
            LauncherPreferences.DEFAULT_PREF.edit().putString(PREF_SELECTED, pack[1]).apply();
            build(root);
        };
        card.setOnClickListener(choose);
        select.setOnClickListener(choose);
        return card;
    }
}
