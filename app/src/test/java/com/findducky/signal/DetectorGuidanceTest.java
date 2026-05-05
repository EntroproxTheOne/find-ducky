package com.findducky.signal;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DetectorGuidanceTest {
    @Test
    public void warmerSignalGuidesUserForwardWhenBearingIsAligned() {
        SignalState state = new SignalState(-59, -62f, SignalTrend.WARMER, SignalZone.GOOD, 75, 12f, 6);

        DetectorGuidance guidance = DetectorGuidance.from(state, 8f, true);

        assertEquals("Move forward slowly", guidance.primaryAction);
        assertTrue(guidance.detail.contains("signal is improving"));
    }

    @Test
    public void strongestBearingToTheRightProducesTurnRightPrompt() {
        SignalState state = new SignalState(-65, -67f, SignalTrend.STEADY, SignalZone.GOOD, 60, 100f, 8);

        DetectorGuidance guidance = DetectorGuidance.from(state, 25f, true);

        assertEquals("Turn right", guidance.primaryAction);
    }

    @Test
    public void uncalibratedDetectorAsksForCalibrationBeforeDirectionalAdvice() {
        SignalState state = new SignalState(-70, -72f, SignalTrend.STEADY, SignalZone.MODERATE, 45, 100f, 2);

        DetectorGuidance guidance = DetectorGuidance.from(state, 25f, false);

        assertEquals("Calibrate sweep", guidance.primaryAction);
    }
}

