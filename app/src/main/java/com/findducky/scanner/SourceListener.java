package com.findducky.scanner;

import com.findducky.model.TrackedSource;

import java.util.List;

public interface SourceListener {
    void onSourcesChanged(List<TrackedSource> sources);
    void onSelectedSourceSeen(TrackedSource source);
    void onScannerMessage(String message);
}

