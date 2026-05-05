package com.findducky.signal;

public class SignalState {
    public final int latestRssi;
    public final float smoothedRssi;
    public final SignalTrend trend;
    public final SignalZone zone;
    public final int confidencePercent;
    public final float strongestBearingDegrees;
    public final int sampleCount;

    public SignalState(
            int latestRssi,
            float smoothedRssi,
            SignalTrend trend,
            SignalZone zone,
            int confidencePercent,
            float strongestBearingDegrees,
            int sampleCount
    ) {
        this.latestRssi = latestRssi;
        this.smoothedRssi = smoothedRssi;
        this.trend = trend;
        this.zone = zone;
        this.confidencePercent = confidencePercent;
        this.strongestBearingDegrees = strongestBearingDegrees;
        this.sampleCount = sampleCount;
    }
}

