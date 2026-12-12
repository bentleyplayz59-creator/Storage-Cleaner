package com.bentleyplayz.storagecleaner;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final List<ApplicationInfo> apps = new ArrayList<>();
    private LinearLayout appList;
    private EditText searchBox;
    private TextView countLabel;
    private PackageManager pm;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(0xFF17212B);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        return b;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        pm = getPackageManager();
        buildScreen();
        loadApps();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(12));
        root.setBackgroundColor(0xFFF4F7FA);

        root.addView(text("Storage Cleaner", 27, true));
        TextView intro = text("Find an app, open its Android storage screen, and clear its cache yourself.", 14, false);
        intro.setTextColor(0xFF526170);
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(-1, -2);
        introParams.topMargin = dp(6);
        root.addView(intro, introParams);

        Button systemButton = button("Open Android storage settings");
        LinearLayout.LayoutParams systemParams = new LinearLayout.LayoutParams(-1, -2);
        systemParams.topMargin = dp(14);
        root.addView(systemButton, systemParams);
        systemButton.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
            if (i.resolveActivity(pm) == null) i = new Intent(Settings.ACTION_SETTINGS);
            startActivity(i);
        });

        TextView note = text("For an individual app: choose it below, then use Storage on its App info screen. Tap Clear cache only. Do not tap Clear data unless you intend to reset that app.", 13, false);
        note.setTextColor(0xFF526170);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(10);
        root.addView(note, noteParams);

        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setHint("Search installed apps");
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, -2);
        searchParams.topMargin = dp(14);
        root.addView(searchBox, searchParams);
        searchBox.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { renderApps(s.toString()); }
            public void afterTextChanged(android.text.Editable e) {}
        });

        countLabel = text("Installed apps", 14, true);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(-1, -2);
        countParams.topMargin = dp(12);
        root.addView(countLabel, countParams);

        ScrollView scroll = new ScrollView(this);
        appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appList);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        scrollParams.topMargin = dp(8);
        root.addView(scroll, scrollParams);
        setContentView(root);
    }

    private void loadApps() {
        apps.clear();
        try { apps.addAll(pm.getInstalledApplications(PackageManager.GET_META_DATA)); } catch (Exception ignored) {}
        Collections.sort(apps, new Comparator<ApplicationInfo>() {
            @Override public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString().compareToIgnoreCase(pm.getApplicationLabel(b).toString());
            }
        });
        renderApps(searchBox == null ? "" : searchBox.getText().toString());
    }

    private void renderApps(String query) {
        if (appList == null) return;
        appList.removeAllViews();
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (ApplicationInfo info : apps) {
            String label;
            try { label = pm.getApplicationLabel(info).toString(); } catch (Exception e) { label = info.packageName; }
            if (!label.toLowerCase(Locale.ROOT).contains(q) && !info.packageName.toLowerCase(Locale.ROOT).contains(q)) continue;
            if (info.packageName.equals(getPackageName())) continue;
            shown++;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(8), dp(8), dp(8));
            row.setBackgroundColor(0xFFFFFFFF);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            rowParams.bottomMargin = dp(7);
            appList.addView(row, rowParams);

            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(pm.getApplicationIcon(info)); } catch (Exception ignored) {}
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(42), dp(42));
            iconParams.rightMargin = dp(10);
            row.addView(icon, iconParams);

            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            details.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
            details.addView(text(label, 15, true));
            TextView pkg = text(info.packageName, 10, false);
            pkg.setTextColor(0xFF667481);
            details.addView(pkg);
            row.addView(details);

            Button open = button("Open");
            row.addView(open);
            View.OnClickListener click = v -> openAppDetails(info.packageName);
            open.setOnClickListener(click);
            row.setOnClickListener(click);
        }
        countLabel.setText(shown + " apps shown · select Open to view Android storage controls");
        if (shown == 0) {
            TextView empty = text("No matching apps.", 14, false);
            empty.setPadding(dp(8), dp(14), dp(8), dp(14));
            appList.addView(empty);
        }
    }

    private void openAppDetails(String packageName) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.parse("package:" + packageName));
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "Android could not open App info for this app.", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (pm != null && appList != null) loadApps();
    }
}
