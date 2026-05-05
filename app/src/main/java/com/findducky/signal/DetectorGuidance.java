package com.findducky.signal;

public class DetectorGuidance {
    public final String primaryAction;
    public final String detail;
    public final float relativeBearingDegrees;

    public DetectorGuidance(String primaryAction, String detail, float relativeBearingDegrees) {
        this.primaryAction = primaryAction;
        this.detail = detail;
        this.relativeBearingDegrees = relativeBearingDegrees;
    }

    public static DetectorGuidance from(SignalState state, float currentBearingDegrees, boolean calibrated) {
        if (!calibrated || state == null || state.sampleCount < 3) {
            return new DetectorGuidance(
                    "Calibrate sweep",
                    "Sweep left and right for a few seconds so Find Ducky can compare signal directions.",
                    0f
            );
        }

        float relative = normalizeRelative(state.strongestBearingDegrees - currentBearingDegrees);
        String action;
        if (Math.abs(relative) <= 18f && state.trend == SignalTrend.WARMER) {
            action = "Move forward slowly";
        } else if (relative > 18f && relative <= 150f) {
            action = "Turn right";
        } else if (relative < -18f && relative >= -150f) {
            action = "Turn left";
        } else if (Math.abs(relative) > 150f) {
            action = "Turn around";
        } else if (state.trend == SignalTrend.COLDER) {
            action = "Back up";
        } else {
            action = "Hold steady";
        }

        return new DetectorGuidance(action, detailFor(state), relative);
    }

    private static String detailFor(SignalState state) {
        if (state.trend == SignalTrend.WARMER) {
            return "The signal is improving. Keep moving slowly and watch for stable green.";
        }
        if (state.trend == SignalTrend.COLDER) {
            return "The signal dropped. Return toward the last stronger direction.";
        }
        if (state.zone == SignalZone.STRONG) {
            return "Strong signal. Make smaller sweeps to narrow the likely area.";
        }
        return "Signal is steady. Rotate slowly to find a stronger direction.";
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

