package com.bentleyplayz.storagecleaner;

import android.app.Activity;
import android.app.AppOpsManager;
import android.app.usage.StorageStats;
import android.app.usage.StorageStatsManager;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.os.UserHandle;
import android.os.storage.StorageManager;
import android.text.format.Formatter;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int TOP_LIMIT = 10;
    private PackageManager pm;
    private LinearLayout resultsList;
    private TextView statusText;
    private TextView countText;
    private Button refreshButton;
    private final ExecutorService scanExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private int scanGeneration = 0;

    private static class CacheApp {
        final ApplicationInfo info;
        final String label;
        final long cacheBytes;

        CacheApp(ApplicationInfo info, String label, long cacheBytes) {
            this.info = info;
            this.label = label;
            this.cacheBytes = cacheBytes;
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(0xFF17212B);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        return button;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        pm = getPackageManager();
        buildScreen();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(12));
        root.setBackgroundColor(0xFFF4F7FA);

        root.addView(text("Storage Cleaner", 27, true));

        TextView intro = text("See which apps are using the most cache. Only the top 10 are shown.", 14, false);
        intro.setTextColor(0xFF526170);
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(-1, -2);
        introParams.topMargin = dp(6);
        root.addView(intro, introParams);

        Button accessButton = button("Grant Usage access");
        LinearLayout.LayoutParams accessParams = new LinearLayout.LayoutParams(-1, -2);
        accessParams.topMargin = dp(12);
        root.addView(accessButton, accessParams);
        accessButton.setOnClickListener(v -> openUsageAccessSettings());

        refreshButton = button("Refresh cache rankings");
        LinearLayout.LayoutParams refreshParams = new LinearLayout.LayoutParams(-1, -2);
        refreshParams.topMargin = dp(6);
        root.addView(refreshButton, refreshParams);
        refreshButton.setOnClickListener(v -> refreshCacheRankings());

        statusText = text("Checking Android access…", 13, false);
        statusText.setTextColor(0xFF526170);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(12);
        root.addView(statusText, statusParams);

        countText = text("", 14, true);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(-1, -2);
        countParams.topMargin = dp(10);
        root.addView(countText, countParams);

        ScrollView scroll = new ScrollView(this);
        resultsList = new LinearLayout(this);
        resultsList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(resultsList);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        scrollParams.topMargin = dp(8);
        root.addView(scroll, scrollParams);

        TextView footer = text("Select an app to open its Android App info page, then choose Storage → Clear cache. Android does not let this app clear another app’s cache automatically. Do not choose Clear data unless you intend to reset that app.", 12, false);
        footer.setTextColor(0xFF526170);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(8);
        root.addView(footer, footerParams);

        setContentView(root);
    }

    private boolean hasUsageAccess() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false;
        AppOpsManager appOps = (AppOpsManager) getSystemService(APP_OPS_SERVICE);
        if (appOps == null) return false;
        int mode;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            mode = appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(), getPackageName());
        } else {
            mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(), getPackageName());
        }
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    private void openUsageAccessSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "Android could not open Usage access settings.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (resultsList != null) refreshCacheRankings();
    }

    @Override
    protected void onDestroy() {
        scanGeneration++;
        scanExecutor.shutdownNow();
        super.onDestroy();
    }

    private void refreshCacheRankings() {
        if (resultsList == null) return;
        resultsList.removeAllViews();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            statusText.setText("Cache-size ranking requires Android 8.0 or newer.");
            countText.setText("");
            return;
        }

        if (!hasUsageAccess()) {
            statusText.setText("Usage access is required to read app cache sizes. Tap “Grant Usage access”, enable Storage Cleaner, then return here.");
            countText.setText("No cache rankings available yet.");
            TextView empty = text("Android protects app storage information. The app will not guess cache sizes.", 14, false);
            empty.setPadding(dp(8), dp(14), dp(8), dp(14));
            resultsList.addView(empty);
            refreshButton.setEnabled(true);
            return;
        }

        final int requestId = ++scanGeneration;
        statusText.setText("Scanning app cache sizes in the background…");
        countText.setText("The screen remains available while Android reports storage statistics.");
        refreshButton.setEnabled(false);

        scanExecutor.execute(() -> {
            List<CacheApp> ranked = new ArrayList<>();
            String scanError = null;
            StorageStatsManager statsManager =
                    (StorageStatsManager) getSystemService(STORAGE_STATS_SERVICE);

            if (statsManager == null) {
                scanError = "Android storage statistics are unavailable on this device.";
            } else {
                List<ApplicationInfo> installed;
                try {
                    installed = pm.getInstalledApplications(PackageManager.GET_META_DATA);
                } catch (Exception e) {
                    installed = Collections.emptyList();
                    scanError = "Android did not allow the installed-app list to be read.";
                }

                for (ApplicationInfo info : installed) {
                    if (Thread.currentThread().isInterrupted()) return;
                    if (info.packageName.equals(getPackageName())) continue;

                    Intent launchIntent;
                    try {
                        launchIntent = pm.getLaunchIntentForPackage(info.packageName);
                    } catch (Exception ignored) {
                        continue;
                    }
                    if (launchIntent == null) continue;

                    try {
                        StorageStats stats = statsManager.queryStatsForPackage(
                                (info.storageUuid != null ? info.storageUuid : StorageManager.UUID_DEFAULT),
                                info.packageName,
                                UserHandle.getUserHandleForUid(info.uid));
                        // Use the package's assigned storage volume, matching Android's per-app storage lookup.
                        // getCacheBytes() already includes external cache where Android accounts for it;
                        // do not add getExternalCacheBytes(), which would double-count that portion.
                        long cacheBytes = stats.getCacheBytes();
                        if (cacheBytes <= 0) continue;

                        String label;
                        try {
                            label = pm.getApplicationLabel(info).toString();
                        } catch (Exception e) {
                            label = info.packageName;
                        }
                        ranked.add(new CacheApp(info, label, cacheBytes));
                    } catch (Exception ignored) {
                        // Android may deny or hide individual package statistics.
                    }
                }
            }

            Collections.sort(ranked, new Comparator<CacheApp>() {
                @Override
                public int compare(CacheApp a, CacheApp b) {
                    return Long.compare(b.cacheBytes, a.cacheBytes);
                }
            });

            final List<CacheApp> result = ranked;
            final String error = scanError;
            mainHandler.post(() -> {
                if (requestId != scanGeneration || isFinishing() || isDestroyed()) return;
                renderCacheRankings(result, error);
            });
        });
    }

    private void renderCacheRankings(List<CacheApp> ranked, String scanError) {
        resultsList.removeAllViews();

        if (scanError != null && ranked.isEmpty()) {
            statusText.setText(scanError);
            countText.setText("No cache rankings available.");
            TextView empty = text("You can try refreshing again. Storage Cleaner does not estimate missing values.", 14, false);
            empty.setPadding(dp(8), dp(14), dp(8), dp(14));
            resultsList.addView(empty);
            refreshButton.setEnabled(true);
            return;
        }

        int total = ranked.size();
        int shown = Math.min(TOP_LIMIT, total);
        for (int i = 0; i < shown; i++) {
            addCacheRow(ranked.get(i), i + 1);
        }

        statusText.setText("Ranked by cache size · largest first");
        countText.setText(total == 0
                ? "No measurable app cache found."
                : "Top " + shown + " apps · " + total + " apps with measurable cache");

        if (shown == 0) {
            TextView empty = text("No cache data was returned. Check that Usage access is enabled for Storage Cleaner, then refresh.", 14, false);
            empty.setPadding(dp(8), dp(14), dp(8), dp(14));
            resultsList.addView(empty);
        }
        refreshButton.setEnabled(true);
    }

    private void addCacheRow(CacheApp app, int rank) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(10), dp(8), dp(10));
        row.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
        rowParams.bottomMargin = dp(8);
        resultsList.addView(row, rowParams);

        ImageView icon = new ImageView(this);
        try {
            Drawable drawable = pm.getApplicationIcon(app.info);
            icon.setImageDrawable(drawable);
        } catch (Exception ignored) {
        }
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(42), dp(42));
        iconParams.rightMargin = dp(10);
        row.addView(icon, iconParams);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        details.addView(text(rank + ". " + app.label, 15, true));
        TextView size = text(formatBytes(app.cacheBytes) + " cache", 13, false);
        size.setTextColor(0xFF176B45);
        details.addView(size);
        row.addView(details);

        Button open = button("Open");
        row.addView(open);
        View.OnClickListener click = v -> openAppDetails(app.info.packageName);
        open.setOnClickListener(click);
        row.setOnClickListener(click);
    }

    private String formatBytes(long bytes) {
        // Use Android's own file-size formatter so units and rounding follow system UI conventions.
        return Formatter.formatFileSize(this, bytes);
    }

    private void openAppDetails(String packageName) {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(android.net.Uri.parse("package:" + packageName));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Android could not open App info for this app.", Toast.LENGTH_LONG).show();
        }
    }
}
