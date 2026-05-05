package com.findducky;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.findducky.camera.CameraPreview;
import com.findducky.favorites.FavoriteStore;
import com.findducky.model.SignalSample;
import com.findducky.model.SourceKind;
import com.findducky.model.TrackedSource;
import com.findducky.scanner.SimulatedSource;
import com.findducky.scanner.SourceListener;
import com.findducky.scanner.SourceRepository;
import com.findducky.signal.DetectorGuidance;
import com.findducky.signal.SignalAnalyzer;
import com.findducky.signal.SignalState;
import com.findducky.ui.DetectorOverlayView;
import com.findducky.ui.SourceAdapter;
import com.findducky.uwb.UwbStatus;

import java.util.List;

public class MainActivity extends Activity implements SourceListener, SensorEventListener {
    private static final int PERMISSION_REQUEST = 42;

    private SourceRepository repository;
    private SourceAdapter adapter;
    private SignalAnalyzer analyzer;
    private FavoriteStore favoriteStore;
    private DetectorOverlayView overlayView;
    private CameraPreview cameraPreview;
    private TextView statusText;
    private TextView targetText;
    private TextView detailText;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private SensorManager sensorManager;
    private final float[] rotationMatrix = new float[9];
    private final float[] orientation = new float[3];
    private float currentBearingDegrees;
    private boolean detailsMode;
    private boolean calibrated;
    private boolean simulatorMode;
    private final float simulatorBearingDegrees = 45f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        analyzer = new SignalAnalyzer();
        favoriteStore = new FavoriteStore(this);
        repository = new SourceRepository(this);
        repository.setListener(this);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        if (hasRequiredPermissions()) {
            showPicker();
            repository.start();
        } else {
            showPermissionScreen();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerSensors();
        if (cameraPreview != null) {
            cameraPreview.start();
        }
        if (hasRequiredPermissions()) {
            repository.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        if (cameraPreview != null) {
            cameraPreview.stop();
        }
        repository.stop();
        stopSimulator();
    }

    private void showPermissionScreen() {
        LinearLayout root = baseColumn();
        root.setGravity(Gravity.CENTER);
        TextView title = text("Find Ducky", 32f, Color.WHITE);
        TextView body = text("Allow camera, Bluetooth, Wi-Fi, and location permissions so the detector can scan nearby signals and visualize hot/cold feedback.", 16f, Color.rgb(180, 190, 186));
        body.setGravity(Gravity.CENTER);
        body.setPadding(40, 24, 40, 32);
        Button button = button("Allow scanner permissions");
        button.setOnClickListener(view -> requestPermissions(requiredPermissions(), PERMISSION_REQUEST));
        root.addView(title);
        root.addView(body);
        root.addView(button);
        setContentView(root);
    }

    private void showPicker() {
        LinearLayout root = baseColumn();
        root.setPadding(0, 36, 0, 0);

        TextView title = text("Pick a signal", 28f, Color.WHITE);
        title.setPadding(28, 0, 28, 18);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(20, 0, 20, 12);
        Button ble = button("Bluetooth");
        Button wifi = button("Wi-Fi");
        Button test = button("Test Signal");
        Button uwb = button("UWB");
        tabs.addView(ble, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        tabs.addView(wifi, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        tabs.addView(test, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        tabs.addView(uwb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        adapter = new SourceAdapter(this);
        ListView listView = new ListView(this);
        listView.setAdapter(adapter);
        listView.setDividerHeight(1);
        listView.setBackgroundColor(Color.rgb(16, 20, 24));
        listView.setOnItemClickListener((parent, view, position, id) -> {
            TrackedSource source = adapter.getSource(position);
            simulatorMode = false;
            repository.select(source.id);
            analyzer.clear();
            calibrated = false;
            showScanner();
        });

        ble.setOnClickListener(view -> adapter.setFilter(SourceKind.BLUETOOTH));
        wifi.setOnClickListener(view -> adapter.setFilter(SourceKind.WIFI));
        test.setOnClickListener(view -> {
            simulatorMode = true;
            TrackedSource source = SimulatedSource.atBearing(currentBearingDegrees, simulatorBearingDegrees);
            repository.inject(source);
            repository.select(source.id);
            analyzer.clear();
            calibrated = false;
            showScanner();
            startSimulator();
        });
        uwb.setOnClickListener(view -> showUwbScreen());

        statusText = text("Scanning nearby BLE and Wi-Fi sources...", 14f, Color.rgb(160, 170, 166));
        statusText.setPadding(28, 16, 28, 16);

        root.addView(title);
        root.addView(tabs);
        root.addView(listView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(statusText);
        setContentView(root);
    }

    private void showScanner() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        cameraPreview = new CameraPreview(this);
        root.addView(cameraPreview, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        overlayView = new DetectorOverlayView(this);
        root.addView(overlayView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(18, 28, 18, 0);
        Button back = button("Sources");
        Button mode = button(detailsMode ? "Full" : "Details");
        Button tools = button("Tools");
        targetText = text(targetLabel(), 15f, Color.WHITE);
        targetText.setGravity(Gravity.CENTER);
        top.addView(back);
        top.addView(targetText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(mode);
        top.addView(tools);
        root.addView(top, frameTop());

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(24, 18, 24, 24);
        bottom.setBackgroundColor(Color.argb(detailsMode ? 210 : 130, 16, 20, 24));
        detailText = text("Tap Tools, calibrate a slow sweep, then follow stronger green readings.", 15f, Color.rgb(226, 236, 232));
        detailText.setGravity(Gravity.CENTER);
        bottom.addView(detailText);
        FrameLayout.LayoutParams bottomParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                detailsMode ? dp(240) : dp(112),
                Gravity.BOTTOM
        );
        root.addView(bottom, bottomParams);

        back.setOnClickListener(view -> {
            if (cameraPreview != null) {
                cameraPreview.stop();
            }
            cameraPreview = null;
            stopSimulator();
            showPicker();
        });
        mode.setOnClickListener(view -> {
            detailsMode = !detailsMode;
            showScanner();
        });
        tools.setOnClickListener(view -> showToolsPanel(root));

        setContentView(root);
        cameraPreview.start();
        updateOverlay();
    }

    private FrameLayout.LayoutParams frameTop() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
    }

    private String targetLabel() {
        if (simulatorMode) {
            return "Simulated Ducky";
        }
        TrackedSource source = repository.selectedSource();
        if (source == null) {
            return "No target";
        }
        String star = favoriteStore.isFavorite(source.id) ? " *" : "";
        return source.name + star + "  " + source.rssi + " dBm";
    }

    private void updateOverlay() {
        if (overlayView == null) {
            return;
        }
        SignalState state = analyzer.currentState();
        overlayView.update(state, analyzer.samples(), currentBearingDegrees, detailsMode);
        if (detailText != null) {
            DetectorGuidance guidance = DetectorGuidance.from(state, currentBearingDegrees, calibrated);
            String trend = state.trend.name().toLowerCase();
            String message = guidance.primaryAction + "\n" + guidance.detail
                    + "\nSignal " + state.latestRssi + " dBm  |  " + state.zone.name().toLowerCase()
                    + "  |  " + trend + "  |  confidence " + state.confidencePercent + "%"
                    + "\nStrongest observed bearing: " + Math.round(state.strongestBearingDegrees)
                    + " deg  |  relative " + Math.round(guidance.relativeBearingDegrees) + " deg";
            detailText.setText(message);
        }
        if (targetText != null) {
            targetText.setText(targetLabel());
        }
    }

    private LinearLayout baseColumn() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(16, 20, 24));
        return root;
    }

    private void showToolsPanel(FrameLayout root) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(24, 24, 24, 24);
        panel.setBackgroundColor(Color.argb(235, 16, 20, 24));

        Button calibrate = button("Calibrate sweep");
        Button favorite = button("Toggle favorite");
        Button reset = button("Reset heat history");
        Button uwb = button("UWB precision");
        TextView hint = text("Calibration clears the current session and starts comparing fresh readings from your next slow sweep.", 14f, Color.rgb(190, 202, 198));
        hint.setPadding(0, 0, 0, 16);

        panel.addView(hint);
        panel.addView(calibrate);
        panel.addView(favorite);
        panel.addView(reset);
        panel.addView(uwb);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.addView(panel, params);

        calibrate.setOnClickListener(view -> {
            analyzer.clear();
            calibrated = true;
            root.removeView(panel);
            Toast.makeText(this, "Calibration started. Sweep slowly.", Toast.LENGTH_SHORT).show();
            updateOverlay();
        });
        favorite.setOnClickListener(view -> {
            TrackedSource source = repository.selectedSource();
            if (source != null) {
                favoriteStore.toggle(source.id);
                Toast.makeText(this, favoriteStore.isFavorite(source.id) ? "Added favorite" : "Removed favorite", Toast.LENGTH_SHORT).show();
                updateOverlay();
            }
            root.removeView(panel);
        });
        reset.setOnClickListener(view -> {
            analyzer.clear();
            calibrated = false;
            root.removeView(panel);
            updateOverlay();
        });
        uwb.setOnClickListener(view -> {
            root.removeView(panel);
            showUwbScreen();
        });
    }

    private void showUwbScreen() {
        stopSimulator();
        UwbStatus status = UwbStatus.notConfigured();
        LinearLayout root = baseColumn();
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 32, 32, 32);
        TextView title = text("UWB Precision", 30f, Color.WHITE);
        TextView state = text(status.title, 20f, Color.rgb(255, 212, 71));
        TextView body = text(status.message + "\n\nThis app is ready for a future UWB adapter layer, but BLE/Wi-Fi detector mode stays confidence-based.", 16f, Color.rgb(190, 202, 198));
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, 24, 0, 24);
        Button back = button("Back to sources");
        back.setOnClickListener(view -> showPicker());
        root.addView(title);
        root.addView(state);
        root.addView(body);
        root.addView(back);
        setContentView(root);
    }

    private void startSimulator() {
        stopSimulator();
        mainHandler.post(simulatorTick);
    }

    private void stopSimulator() {
        mainHandler.removeCallbacks(simulatorTick);
    }

    private final Runnable simulatorTick = new Runnable() {
        @Override
        public void run() {
            if (!simulatorMode) {
                return;
            }
            repository.inject(SimulatedSource.atBearing(currentBearingDegrees, simulatorBearingDegrees));
            mainHandler.postDelayed(this, 700L);
        }
    };

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setBackgroundColor(Color.rgb(35, 48, 56));
        return button;
    }

    private TextView text(String value, float size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        return text;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private boolean hasRequiredPermissions() {
        for (String permission : requiredPermissions()) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private String[] requiredPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.NEARBY_WIFI_DEVICES
            };
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
            };
        }
        return new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_FINE_LOCATION
        };
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST && hasRequiredPermissions()) {
            showPicker();
            repository.start();
        } else {
            Toast.makeText(this, "Scanner permissions are required for this build.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onSourcesChanged(List<TrackedSource> sources) {
        runOnUiThread(() -> {
            if (adapter != null) {
                adapter.setSources(sources);
            }
            if (statusText != null) {
                statusText.setText("Found " + sources.size() + " sources. Tap one to track.");
            }
        });
    }

    @Override
    public void onSelectedSourceSeen(TrackedSource source) {
        if (!source.id.equals(repository.selectedSourceId())) {
            return;
        }
        SignalSample sample = new SignalSample(
                source.id,
                source.rssi,
                source.lastSeenMillis,
                currentBearingDegrees,
                (float) Math.toDegrees(orientation[1]),
                (float) Math.toDegrees(orientation[2]),
                0f,
                0f,
                0f
        );
        analyzer.addSample(sample);
        runOnUiThread(this::updateOverlay);
    }

    @Override
    public void onScannerMessage(String message) {
        runOnUiThread(() -> {
            if (statusText != null) {
                statusText.setText(message);
            } else {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void registerSensors() {
        if (sensorManager == null) {
            return;
        }
        Sensor rotation = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (rotation != null) {
            sensorManager.registerListener(this, rotation, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values);
            SensorManager.getOrientation(rotationMatrix, orientation);
            currentBearingDegrees = (float) Math.toDegrees(orientation[0]);
            if (currentBearingDegrees < 0f) {
                currentBearingDegrees += 360f;
            }
            updateOverlay();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
