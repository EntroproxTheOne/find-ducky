package com.findducky.scanner;

import com.findducky.model.SourceKind;
import com.findducky.model.TrackedSource;

public class SimulatedSource {
    public static final String ID = "BLUETOOTH:SIMULATED_DUCKY";

    private SimulatedSource() {
    }

    public static TrackedSource atBearing(float currentBearingDegrees, float targetBearingDegrees) {
        float delta = Math.abs(normalizeRelative(targetBearingDegrees - currentBearingDegrees));
        int rssi = -88 + Math.round((180f - Math.min(180f, delta)) / 180f * 38f);
        return new TrackedSource(SourceKind.BLUETOOTH, ID, "Simulated Ducky", rssi, System.currentTimeMillis());
    }

    private static float normalizeRelative(float value) {
        float normalized = value % 360f;
        if (normalized > 180f) {
            normalized -= 360f;
        }
        if (normalized < -180f) {
            normalized += 360f;
        }
        return normalized;
    }
}

