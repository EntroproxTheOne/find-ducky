package com.findducky.scanner;

import android.content.Context;

import com.findducky.model.TrackedSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SourceRepository implements SourceListener {
    private final Map<String, TrackedSource> sources = new LinkedHashMap<>();
    private final BleSourceScanner bleScanner;
    private final WifiSourceScanner wifiScanner;
    private SourceListener listener;
    private String selectedSourceId;

    public SourceRepository(Context context) {
        bleScanner = new BleSourceScanner(context, sources, this);
        wifiScanner = new WifiSourceScanner(context, sources, this);
    }

    public void setListener(SourceListener listener) {
        this.listener = listener;
        if (listener != null) {
            listener.onSourcesChanged(SourceSorter.sorted(sources));
        }
    }

    public void start() {
        bleScanner.start();
        wifiScanner.start();
    }

    public void stop() {
        bleScanner.stop();
        wifiScanner.stop();
    }

    public void select(String sourceId) {
        selectedSourceId = sourceId;
    }

    public String selectedSourceId() {
        return selectedSourceId;
    }

    public TrackedSource selectedSource() {
        return selectedSourceId == null ? null : sources.get(selectedSourceId);
    }

    public void inject(TrackedSource source) {
        sources.put(source.id, source);
        onSelectedSourceSeen(source);
        onSourcesChanged(SourceSorter.sorted(sources));
    }

    @Override
    public void onSourcesChanged(List<TrackedSource> sources) {
        if (listener != null) {
            listener.onSourcesChanged(sources);
        }
    }

    @Override
    public void onSelectedSourceSeen(TrackedSource source) {
        if (listener != null && source.id.equals(selectedSourceId)) {
            listener.onSelectedSourceSeen(source);
        }
    }

    @Override
    public void onScannerMessage(String message) {
        if (listener != null) {
            listener.onScannerMessage(message);
        }
    }
}
