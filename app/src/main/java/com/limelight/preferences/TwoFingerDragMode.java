package com.limelight.preferences;

/** How parallel two-finger movement is handled outside navigation mode. */
public enum TwoFingerDragMode {
    SCROLL, PAN, AUTOMATIC;

    public static TwoFingerDragMode fromPreference(String value) {
        if ("pan".equals(value)) {
            return PAN;
        }
        if ("automatic".equals(value)) {
            return AUTOMATIC;
        }
        return SCROLL;
    }

    public boolean shouldPan(boolean canPan) {
        return this == PAN || (this == AUTOMATIC && canPan);
    }
}
