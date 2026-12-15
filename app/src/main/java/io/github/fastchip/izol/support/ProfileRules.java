package io.github.fastchip.izol.support;

/** Policy invariants independent of Android services. */
public final class ProfileRules {
    private ProfileRules() {}
    public static final long LIMIT_MS = 5 * 60 * 1000L;
    public static String channelName(String label) {
        return label == null || label.trim().isEmpty() ? "izol" : label.trim();
    }
    public static boolean canOpen(boolean managedOwner, boolean restrictedByUs,
            boolean effectiveRestriction, boolean exactAlarm, boolean unlocked) {
        return managedOwner && restrictedByUs && effectiveRestriction && exactAlarm && unlocked;
    }
    public static long remaining(long deadline, long now) {
        return deadline > now && deadline - now <= LIMIT_MS ? deadline - now : 0L;
    }
}
