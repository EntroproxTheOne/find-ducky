package com.findducky.signal;

import com.findducky.model.SignalSample;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SignalAnalyzer {
    private static final int MAX_SAMPLES = 60;
    private static final float ALPHA = 0.35f;

    private final ArrayDeque<SignalSample> samples = new ArrayDeque<>();
    private Float smoothedRssi;

    public void clear() {
        samples.clear();
        smoothedRssi = null;
    }

    public void addSample(SignalSample sample) {
        if (sample == null) {
            return;
        }
        samples.addLast(sample);
        while (samples.size() > MAX_SAMPLES) {
            samples.removeFirst();
        }
        if (smoothedRssi == null) {
            smoothedRssi = (float) sample.rssi;
        } else {
            smoothedRssi = (ALPHA * sample.rssi) + ((1f - ALPHA) * smoothedRssi);
        }
    }

    public SignalState currentState() {
        if (samples.isEmpty() || smoothedRssi == null) {
            return new SignalState(-100, -100f, SignalTrend.UNKNOWN, SignalZone.WEAK, 0, 0f, 0);
        }

        SignalSample latest = samples.getLast();
        SignalTrend trend = trend();
        float displayRssi = Math.max(latest.rssi, smoothedRssi);
        SignalZone zone = zone(displayRssi);
        int confidence = confidencePercent(zone, samples.size());
        float strongestBearing = strongestBearing();

        return new SignalState(latest.rssi, smoothedRssi, trend, zone, confidence, strongestBearing, samples.size());
    }

    public List<SignalSample> samples() {
        return new ArrayList<>(samples);
    }

    private SignalTrend trend() {
        if (samples.size() < 3) {
            return SignalTrend.UNKNOWN;
        }
        List<SignalSample> list = new ArrayList<>(samples);
        int split = Math.max(1, list.size() / 2);
        float older = averageRssi(list.subList(0, split));
        float newer = averageRssi(list.subList(split, list.size()));
        float delta = newer - older;
        if (delta >= 4f) {
            return SignalTrend.WARMER;
        }
        if (delta <= -4f) {
            return SignalTrend.COLDER;
        }
        return SignalTrend.STEADY;
    }

    private static float averageRssi(List<SignalSample> list) {
        int total = 0;
        for (SignalSample sample : list) {
            total += sample.rssi;
        }
        return total / (float) list.size();
    }

    private static SignalZone zone(float rssi) {
        if (rssi >= -55f) {
            return SignalZone.STRONG;
        }
        if (rssi >= -68f) {
            return SignalZone.GOOD;
        }
        if (rssi >= -80f) {
            return SignalZone.MODERATE;
        }
        return SignalZone.WEAK;
    }

    private static int confidencePercent(SignalZone zone, int sampleCount) {
        int sampleScore = Math.min(35, sampleCount * 5);
        int zoneScore;
        switch (zone) {
            case STRONG:
                zoneScore = 60;
                break;
            case GOOD:
                zoneScore = 35;
                break;
            case MODERATE:
                zoneScore = 20;
                break;
            case WEAK:
            default:
                zoneScore = 5;
                break;
        }
        return Math.min(100, sampleScore + zoneScore);
    }

    private float strongestBearing() {
        SignalSample strongest = samples.stream()
                .max(Comparator.comparingInt(sample -> sample.rssi))
                .orElse(samples.getLast());
        return strongest.bearingDegrees;
    }
}
