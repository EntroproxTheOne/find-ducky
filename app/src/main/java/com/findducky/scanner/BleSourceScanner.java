package com.findducky.scanner;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import com.findducky.model.SourceKind;
import com.findducky.model.TrackedSource;

import java.util.Map;

public class BleSourceScanner {
    private final Context context;
    private final Map<String, TrackedSource> sources;
    private final SourceListener listener;
    private BluetoothLeScanner scanner;
    private boolean running;

    public BleSourceScanner(Context context, Map<String, TrackedSource> sources, SourceListener listener) {
        this.context = context.getApplicationContext();
        this.sources = sources;
        this.listener = listener;
    }

    @SuppressLint("MissingPermission")
    public void start() {
        if (running || !hasPermission()) {
            return;
        }
        BluetoothManager manager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
        BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
        if (adapter == null || !adapter.isEnabled()) {
            listener.onScannerMessage("Bluetooth is off");
            return;
        }
        scanner = adapter.getBluetoothLeScanner();
        if (scanner == null) {
            listener.onScannerMessage("BLE scanner unavailable");
            return;
        }
        scanner.startScan(callback);
        running = true;
    }

    @SuppressLint("MissingPermission")
    public void stop() {
        if (!running || scanner == null || !hasPermission()) {
            running = false;
            return;
        }
        scanner.stopScan(callback);
        running = false;
    }

    private boolean hasPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
        }
        return context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private final ScanCallback callback = new ScanCallback() {
        @Override
        public void onScanResult(int callbackType, ScanResult result) {
            BluetoothDevice device = result.getDevice();
            String address = "unknown";
            String name = "BLE device";
            if (hasPermission()) {
                try {
                    address = device.getAddress();
                    if (device.getName() != null) {
                        name = device.getName();
                    }
                } catch (SecurityException ignored) {
                    address = "restricted";
                }
            }
            TrackedSource source = new TrackedSource(
                    SourceKind.BLUETOOTH,
                    SourceKind.BLUETOOTH.name() + ":" + address,
                    name,
                    result.getRssi(),
                    System.currentTimeMillis()
            );
            sources.put(source.id, source);
            listener.onSelectedSourceSeen(source);
            listener.onSourcesChanged(SourceSorter.sorted(sources));
        }

        @Override
        public void onScanFailed(int errorCode) {
            listener.onScannerMessage("BLE scan failed: " + errorCode);
        }
    };
}

