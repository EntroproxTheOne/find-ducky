package com.findducky.scanner;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import com.findducky.model.SourceKind;
import com.findducky.model.TrackedSource;

import java.util.List;
import java.util.Map;

public class WifiSourceScanner {
    private final Context context;
    private final Map<String, TrackedSource> sources;
    private final SourceListener listener;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WifiManager wifiManager;
    private boolean running;

    public WifiSourceScanner(Context context, Map<String, TrackedSource> sources, SourceListener listener) {
        this.context = context.getApplicationContext();
        this.sources = sources;
        this.listener = listener;
    }

    public void start() {
        if (running || !hasPermission()) {
            return;
        }
        wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        if (wifiManager == null) {
            listener.onScannerMessage("Wi-Fi scanner unavailable");
            return;
        }
        context.registerReceiver(receiver, new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION));
        running = true;
        requestScan();
    }

    public void stop() {
        if (!running) {
            return;
        }
        try {
            context.unregisterReceiver(receiver);
        } catch (IllegalArgumentException ignored) {
        }
        handler.removeCallbacks(scanRunnable);
        running = false;
    }

    private void requestScan() {
        if (!running || wifiManager == null) {
            return;
        }
        boolean started = wifiManager.startScan();
        if (!started) {
            readResults();
        }
        handler.postDelayed(scanRunnable, 12000L);
    }

    private final Runnable scanRunnable = this::requestScan;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            readResults();
        }
    };

    private void readResults() {
        if (wifiManager == null || !hasPermission()) {
            return;
        }
        try {
            List<ScanResult> results = wifiManager.getScanResults();
            long now = System.currentTimeMillis();
            for (ScanResult result : results) {
                String bssid = result.BSSID == null ? result.SSID : result.BSSID;
                String ssid = result.SSID == null || result.SSID.isEmpty() ? "Hidden Wi-Fi" : result.SSID;
                TrackedSource source = new TrackedSource(
                        SourceKind.WIFI,
                        SourceKind.WIFI.name() + ":" + bssid,
                        ssid,
                        result.level,
                        now
                );
                sources.put(source.id, source);
                listener.onSelectedSourceSeen(source);
            }
            listener.onSourcesChanged(SourceSorter.sorted(sources));
        } catch (SecurityException exception) {
            listener.onScannerMessage("Wi-Fi permission blocked scan results");
        }
    }

    private boolean hasPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.checkSelfPermission(Manifest.permission.NEARBY_WIFI_DEVICES) == PackageManager.PERMISSION_GRANTED
                    || context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }
        return context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }
}

