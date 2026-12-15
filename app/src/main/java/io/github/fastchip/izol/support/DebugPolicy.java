package io.github.fastchip.izol.support;

import android.app.AlarmManager;
import android.app.KeyguardManager;
import android.app.PendingIntent;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.SystemClock;
import android.os.UserManager;
import android.util.Log;

import io.github.fastchip.izol.receivers.DebugExpiry;
import io.github.fastchip.izol.receivers.ShelterDeviceAdminReceiver;

/** Only adjusts this DPC's own per-profile policy. Does not enable adb or pair hosts. */
public final class DebugPolicy {
    private DebugPolicy() {}
    private static final String KEY = UserManager.DISALLOW_DEBUGGING_FEATURES;
    private static final String END = "restore_before";
    private static final String TAG = "izol-policy";
    private static SharedPreferences prefs(Context c) {
        return c.createDeviceProtectedStorageContext().getSharedPreferences("debug_window", Context.MODE_PRIVATE);
    }
    private static ComponentName admin(Context c) {
        return new ComponentName(c, ShelterDeviceAdminReceiver.class);
    }
    public static boolean owner(Context c) {
        DevicePolicyManager d = c.getSystemService(DevicePolicyManager.class);
        return Build.VERSION.SDK_INT >= 30 && d != null && d.isProfileOwnerApp(c.getPackageName())
                && c.getSystemService(UserManager.class).isManagedProfile() && d.isAdminActive(admin(c));
    }
    public static boolean exact(Context c) {
        return Build.VERSION.SDK_INT < 31 || c.getSystemService(AlarmManager.class).canScheduleExactAlarms();
    }
    public static boolean restricted(Context c) {
        return c.getSystemService(UserManager.class).hasUserRestriction(KEY);
    }
    private static boolean ours(Context c) {
        return c.getSystemService(DevicePolicyManager.class).getUserRestrictions(admin(c)).getBoolean(KEY);
    }
    private static PendingIntent alarm(Context c, int id) {
        return PendingIntent.getBroadcast(c, id, new Intent(c, DebugExpiry.class), PendingIntent.FLAG_IMMUTABLE);
    }
    public static long deadline(Context c) { return prefs(c).getLong(END, 0); }
    public static synchronized boolean open(Context c) {
        try {
            if (deadline(c) != 0 || !owner(c)) return false;
            KeyguardManager keyguard = c.getSystemService(KeyguardManager.class);
            if (!ProfileRules.canOpen(owner(c), ours(c), restricted(c), exact(c),
                    keyguard.isDeviceSecure() && !keyguard.isDeviceLocked())) return false;
            long end = SystemClock.elapsedRealtime() + ProfileRules.LIMIT_MS;
            if (!prefs(c).edit().putLong(END, end).commit()) return false;
            AlarmManager a = c.getSystemService(AlarmManager.class);
            // Backup remains if Android revokes exact-alarm access and kills the app.
            a.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, end, alarm(c, 2));
            a.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, end, alarm(c, 1));
            c.getSystemService(DevicePolicyManager.class).clearUserRestriction(admin(c), KEY);
            if (!restricted(c) && !ours(c)) return true;
        } catch (RuntimeException e) {
            Log.w(TAG, "Cannot start a temporary session", e);
        }
        close(c);
        return false;
    }
    public static synchronized boolean close(Context c) {
        if (deadline(c) == 0) return true;
        try {
            if (!owner(c)) return false;
            c.getSystemService(DevicePolicyManager.class).addUserRestriction(admin(c), KEY);
            if (!ours(c) || !restricted(c)) throw new IllegalStateException("Policy not restored yet");
            if (!prefs(c).edit().remove(END).commit()) return false;
            AlarmManager a = c.getSystemService(AlarmManager.class);
            a.cancel(alarm(c, 1));
            a.cancel(alarm(c, 2));
            return true;
        } catch (RuntimeException e) {
            Log.e(TAG, "Restriction restore needs retry", e);
            try {
                c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        SystemClock.elapsedRealtime() + 15000L, alarm(c, 3));
            } catch (RuntimeException retryError) { Log.e(TAG, "Could not schedule retry", retryError); }
            return false;
        }
    }
    public static void recover(Context c) {
        if (deadline(c) != 0) close(c);
    }
}
