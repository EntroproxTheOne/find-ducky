package com.findducky.model;

public class SignalSample {
    public final String targetId;
    public final int rssi;
    public final long timestampMillis;
    public final float bearingDegrees;
    public final float pitchDegrees;
    public final float rollDegrees;
    public final float xMeters;
    public final float yMeters;
    public final float zMeters;

    public SignalSample(
            String targetId,
            int rssi,
            long timestampMillis,
            float bearingDegrees,
            float pitchDegrees,
            float rollDegrees,
            float xMeters,
            float yMeters,
            float zMeters
    ) {
        this.targetId = targetId;
        this.rssi = rssi;
        this.timestampMillis = timestampMillis;
        this.bearingDegrees = normalizeBearing(bearingDegrees);
        this.pitchDegrees = pitchDegrees;
        this.rollDegrees = rollDegrees;
        this.xMeters = xMeters;
        this.yMeters = yMeters;
        this.zMeters = zMeters;
    }

    private static float normalizeBearing(float bearing) {
        float normalized = bearing % 360f;
        return normalized < 0f ? normalized + 360f : normalized;
    }
}

