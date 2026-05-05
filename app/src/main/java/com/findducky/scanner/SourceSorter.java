package com.findducky.scanner;

import com.findducky.model.TrackedSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class SourceSorter {
    private SourceSorter() {
    }

    public static List<TrackedSource> sorted(Map<String, TrackedSource> sources) {
        List<TrackedSource> list = new ArrayList<>(sources.values());
        list.sort(Comparator
                .comparingInt((TrackedSource source) -> source.rssi)
                .reversed()
                .thenComparing(source -> source.name));
        return list;
    }
}

