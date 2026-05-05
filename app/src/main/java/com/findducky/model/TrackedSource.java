package com.findducky.model;

public class TrackedSource {
    public final SourceKind kind;
    public final String id;
    public final String name;
    public final int rssi;
    public final long lastSeenMillis;

    public TrackedSource(SourceKind kind, String id, String name, int rssi, long lastSeenMillis) {
        this.kind = kind;
        this.id = id;
        this.name = name == null || name.trim().isEmpty() ? "Unnamed" : name;
        this.rssi = rssi;
        this.lastSeenMillis = lastSeenMillis;
    }

    public String label() {
        return name + "  " + rssi + " dBm";
    }
}

