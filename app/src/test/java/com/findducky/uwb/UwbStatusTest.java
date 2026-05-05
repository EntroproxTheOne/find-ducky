package com.findducky.uwb;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class UwbStatusTest {
    @Test
    public void disabledStatusExplainsThatUwbNeedsCompatibleTags() {
        UwbStatus status = UwbStatus.notConfigured();

        assertEquals(false, status.enabled);
        assertEquals("UWB not configured", status.title);
        assertEquals("Connect a compatible UWB tag/device to enable precision ranging.", status.message);
    }
}

