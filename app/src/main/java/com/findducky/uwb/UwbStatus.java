package com.findducky.uwb;

public class UwbStatus {
    public final boolean enabled;
    public final String title;
    public final String message;

    public UwbStatus(boolean enabled, String title, String message) {
        this.enabled = enabled;
        this.title = title;
        this.message = message;
    }

    public static UwbStatus notConfigured() {
        return new UwbStatus(
                false,
                "UWB not configured",
                "Connect a compatible UWB tag/device to enable precision ranging."
        );
    }
}

