/*
 * Copyright (C) 2026 MEKE OS
 * Licensed under the Apache License, Version 2.0.
 */
package org.meke.launcher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final String PREFS = "meke_launcher";
    private static final String PREF_DARK = "dark_theme";
    private static final int[] DARK_GRADIENT = {0xFF10182D, 0xFF202B49, 0xFF303A5D};
    private static final int[] LIGHT_GRADIENT = {0xFFE6ECFF, 0xFFDCE6FA, 0xFFF3E9FF};

    private final Handler handler = new Handler();
    private final List<AppEntry> installedApps = new ArrayList<>();
    private boolean darkTheme;
    private TextView clockView;
    private TextView dateView;
    private GridLayout appGrid;
    private EditText searchView;
    private LinearLayout root;

    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            if (clockView != null && dateView != null) {
                Date now = new Date();
                clockView.setText(DateFormat.getTimeInstance(
                        DateFormat.SHORT, Locale.getDefault()).format(now));
                dateView.setText(DateFormat.getDateInstance(
                        DateFormat.FULL, Locale.getDefault()).format(now));
            }
            handler.postDelayed(this, 30_000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        darkTheme = preferences.getBoolean(PREF_DARK, true);
        loadApps();
        buildHome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(clockTick);
        handler.post(clockTick);
        loadApps();
        if (searchView != null) {
            renderApps(searchView.getText().toString());
        }
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(clockTick);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void loadApps() {
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager manager = getPackageManager();
        List<ResolveInfo> results = manager.queryIntentActivities(launcherIntent, 0);
        installedApps.clear();

        for (ResolveInfo info : results) {
            if (info.activityInfo == null) {
                continue;
            }
            String label = info.loadLabel(manager).toString();
            String packageName = info.activityInfo.packageName;
            Intent launchIntent = manager.getLaunchIntentForPackage(packageName);
            if (launchIntent != null) {
                installedApps.add(new AppEntry(label, info.loadIcon(manager), launchIntent));
            }
        }

        Collections.sort(installedApps, (left, right) ->
                left.label.toLowerCase(Locale.getDefault())
                        .compareTo(right.label.toLowerCase(Locale.getDefault())));
    }

    private void buildHome() {
        final int textPrimary = darkTheme ? Color.WHITE : 0xFF17213C;
        final int textSecondary = darkTheme ? 0xFFD5DDF5 : 0xFF52617F;
        final int tileColor = darkTheme ? 0x24FFFFFF : 0xBFFFFFFF;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(18), dp(22), dp(10));
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                darkTheme ? DARK_GRADIENT : LIGHT_GRADIENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(page, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView brand = text("MEKE OS", 13, textSecondary, true);
        brand.setLetterSpacing(0.16f);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(42), 1f));

        TextView themeButton = text(darkTheme ? "☼" : "◐", 25, textPrimary, false);
        themeButton.setGravity(Gravity.CENTER);
        themeButton.setBackground(roundRect(tileColor, dp(18)));
        header.addView(themeButton, new LinearLayout.LayoutParams(dp(48), dp(42)));
        themeButton.setOnClickListener(view -> {
            darkTheme = !darkTheme;
            getSharedPreferences(PREFS, MODE_PRIVATE)
                    .edit().putBoolean(PREF_DARK, darkTheme).apply();
            buildHome();
        });
        page.addView(header);

        clockView = text("", 54, textPrimary, false);
        clockView.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clockView.setPadding(0, dp(22), 0, 0);
        page.addView(clockView);

        dateView = text("", 14, textSecondary, false);
        dateView.setPadding(0, 0, 0, dp(22));
        page.addView(dateView);

        searchView = new EditText(this);
        searchView.setSingleLine(true);
        searchView.setTextSize(15);
        searchView.setTextColor(textPrimary);
        searchView.setHintTextColor(textSecondary);
        searchView.setHint(getString(R.string.search_apps));
        searchView.setPadding(dp(16), 0, dp(16), 0);
        searchView.setBackground(roundRect(tileColor, dp(18)));
        searchView.setMinHeight(dp(52));
        searchView.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        page.addView(searchView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        LinearLayout quickActions = new LinearLayout(this);
        quickActions.setOrientation(LinearLayout.HORIZONTAL);
        quickActions.setGravity(Gravity.CENTER);
        quickActions.setPadding(0, dp(16), 0, dp(22));
        quickActions.addView(actionChip("Internet", textPrimary, tileColor,
                () -> openSettingsPanel(Settings.Panel.ACTION_INTERNET_CONNECTIVITY,
                        Settings.ACTION_WIFI_SETTINGS)), weightedChip());
        quickActions.addView(actionChip("Bluetooth", textPrimary, tileColor,
                () -> openSettingsPanel(null, Settings.ACTION_BLUETOOTH_SETTINGS)), weightedChip());
        quickActions.addView(actionChip("Settings", textPrimary, tileColor,
                () -> openSettingsPanel(null, Settings.ACTION_SETTINGS)), weightedChip());
        page.addView(quickActions);

        TextView appsTitle = text("Your apps", 19, textPrimary, true);
        appsTitle.setPadding(0, 0, 0, dp(12));
        page.addView(appsTitle);

        appGrid = new GridLayout(this);
        appGrid.setColumnCount(4);
        appGrid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        page.addView(appGrid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        renderApps("");
        searchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderApps(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        handler.removeCallbacks(clockTick);
        handler.post(clockTick);
    }

    private void renderApps(String query) {
        if (appGrid == null) {
            return;
        }
        appGrid.removeAllViews();
        String needle = query.trim().toLowerCase(Locale.getDefault());
        int textColor = darkTheme ? Color.WHITE : 0xFF17213C;
        int tileColor = darkTheme ? 0x24FFFFFF : 0xBFFFFFFF;
        int shown = 0;

        for (AppEntry app : installedApps) {
            if (!app.label.toLowerCase(Locale.getDefault()).contains(needle)) {
                continue;
            }

            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setBackground(roundRect(tileColor, dp(17)));
            tile.setPadding(dp(4), dp(10), dp(4), dp(8));

            ImageView icon = new ImageView(this);
            icon.setImageDrawable(app.icon);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            tile.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));

            TextView label = text(app.label, 11, textColor, false);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            label.setPadding(dp(2), dp(5), dp(2), 0);
            tile.addView(label, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(34)));

            tile.setContentDescription(app.label);
            tile.setOnClickListener(view -> {
                try {
                    startActivity(app.launchIntent);
                } catch (ActivityNotFoundException ignored) {
                    loadApps();
                    renderApps(searchView == null ? "" : searchView.getText().toString());
                }
            });

            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            params.height = dp(112);
            params.setMargins(dp(4), dp(4), dp(4), dp(4));
            appGrid.addView(tile, params);
            shown++;
        }

        if (shown == 0) {
            TextView empty = text(getString(R.string.no_apps), 14, textColor, false);
            empty.setPadding(0, dp(22), 0, dp(22));
            appGrid.addView(empty);
        }
    }

    private View actionChip(String label, int textColor, int background, Runnable action) {
        TextView chip = text(label, 12, textColor, true);
        chip.setGravity(Gravity.CENTER);
        chip.setBackground(roundRect(background, dp(18)));
        chip.setMinHeight(dp(44));
        chip.setOnClickListener(view -> action.run());
        return chip;
    }

    private LinearLayout.LayoutParams weightedChip() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(44), 1f);
        params.setMargins(dp(3), 0, dp(3), 0);
        return params;
    }

    private void openSettingsPanel(String panelAction, String fallbackAction) {
        try {
            Intent intent = panelAction == null
                    ? new Intent(fallbackAction)
                    : new Intent(panelAction);
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException firstError) {
            try {
                startActivity(new Intent(fallbackAction));
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // The device does not expose this settings screen.
            }
        }
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private GradientDrawable roundRect(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class AppEntry {
        final String label;
        final android.graphics.drawable.Drawable icon;
        final Intent launchIntent;

        AppEntry(String label, android.graphics.drawable.Drawable icon, Intent launchIntent) {
            this.label = label;
            this.icon = icon;
            this.launchIntent = launchIntent;
        }
    }
}
