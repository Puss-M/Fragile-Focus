package com.glassheart.fragilefocus.monitoring;

/** Reducer for the ordered Android foreground-event stream, independent of Android APIs. */
public final class ForegroundObservation {
    private ForegroundObservation() {}
    public static String transition(String previous, String eventPackage, boolean entered) {
        if (eventPackage == null) return previous;
        if (entered) return eventPackage;
        return eventPackage.equals(previous) ? null : previous;
    }
}
