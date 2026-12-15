package io.github.fastchip.izol.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import io.github.fastchip.izol.support.DebugPolicy;

/** Private, restore-only receiver for alarm, reboot and app replacement. */
public final class DebugExpiry extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        DebugPolicy.recover(context);
    }
}
