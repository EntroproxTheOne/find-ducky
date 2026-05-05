package com.findducky.signal;

import com.findducky.model.SignalSample;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SignalAnalyzerTest {
    @Test
    public void emptyAnalyzerStartsWithUnknownWeakState() {
        SignalAnalyzer analyzer = new SignalAnalyzer();

        SignalState state = analyzer.currentState();

        assertEquals(SignalTrend.UNKNOWN, state.trend);
        assertEquals(SignalZone.WEAK, state.zone);
        assertEquals(0, state.confidencePercent);
    }

    @Test
    public void strongerReadingsBecomeWarmerAndHigherConfidence() {
        SignalAnalyzer analyzer = new SignalAnalyzer();

        analyzer.addSample(new SignalSample("target", -88, 0L, 10f, 0f, 0f, 0f, 0f, 0f));
        analyzer.addSample(new SignalSample("target", -78, 1000L, 12f, 0f, 0f, 0f, 0f, 0f));
        analyzer.addSample(new SignalSample("target", -63, 2000L, 14f, 0f, 0f, 0f, 0f, 0f));

        SignalState state = analyzer.currentState();

        assertEquals(SignalTrend.WARMER, state.trend);
        assertEquals(SignalZone.GOOD, state.zone);
        assertTrue(state.confidencePercent >= 50);
    }

    @Test
    public void strongestBearingUsesBestSmoothedSignal() {
        SignalAnalyzer analyzer = new SignalAnalyzer();

        analyzer.addSample(new SignalSample("target", -82, 0L, 15f, 0f, 0f, 0f, 0f, 0f));
        analyzer.addSample(new SignalSample("target", -58, 1000L, 91f, 0f, 0f, 0f, 0f, 0f));
        analyzer.addSample(new SignalSample("target", -76, 2000L, 180f, 0f, 0f, 0f, 0f, 0f));

        SignalState state = analyzer.currentState();

        assertEquals(91f, state.strongestBearingDegrees, 0.1f);
    }
}

