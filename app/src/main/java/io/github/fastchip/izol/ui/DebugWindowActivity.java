package io.github.fastchip.izol.ui;

import android.app.KeyguardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import io.github.fastchip.izol.R;
import io.github.fastchip.izol.support.DebugPolicy;
import io.github.fastchip.izol.support.ProfileRules;

/** A launcher entry in the work profile only. Never trust launch parameters or restored state. */
public final class DebugWindowActivity extends AppCompatActivity {
    private static final int CONFIRM = 51;
    private final Handler timer = new Handler(Looper.getMainLooper());
    private TextView status;
    private Button action;
    private boolean pending, confirmed, active, resumed;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!DebugPolicy.owner(this)) { finish(); return; }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(24 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(scroll, (v, wi) -> {
            Insets b = wi.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(pad+b.left, pad+b.top, pad+b.right, pad+b.bottom);
            return wi;
        });
        TextView title = new TextView(this); title.setText(R.string.adb_label); title.setTextSize(26);
        status = new TextView(this); status.setTextSize(20); status.setPadding(0,pad,0,pad);
        TextView notice = new TextView(this); notice.setText(R.string.adb_notice); notice.setTextSize(16);
        notice.setPadding(0,0,0,pad);
        action = new Button(this); action.setAllCaps(false); action.setFilterTouchesWhenObscured(true);
        action.setOnClickListener(v -> click());
        body.addView(title); body.addView(status); body.addView(notice); body.addView(action);
        scroll.addView(body); setContentView(scroll);
    }

    private void click() {
        if (!resumed || !hasWindowFocus() || pending) return;
        if (DebugPolicy.deadline(this) != 0) { stopSession(); render(); return; }
        try {
            if (!DebugPolicy.exact(this)) {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
                return;
            }
            KeyguardManager km = getSystemService(KeyguardManager.class);
            Intent proof = km.createConfirmDeviceCredentialIntent(getString(R.string.adb_label), getString(R.string.adb_start));
            if (proof == null || !km.isDeviceSecure()) { status.setText(R.string.adb_error); return; }
            pending = true;
            startActivityForResult(proof, CONFIRM);
        } catch (RuntimeException e) {
            pending = false;
            status.setText(DebugPolicy.exact(this) ? R.string.adb_error : R.string.adb_alarm_error);
        }
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == CONFIRM) { confirmed = pending && result == RESULT_OK; pending = false; }
    }
    @Override protected void onResume() {
        super.onResume(); resumed = true;
        if (status == null) return;
        boolean grant = confirmed;
        confirmed = false;
        if (grant) active = DebugPolicy.open(this);
        render();
        if (grant && !active && DebugPolicy.deadline(this) == 0) status.setText(R.string.adb_error);
    }
    private void render() {
        timer.removeCallbacksAndMessages(null);
        long end = DebugPolicy.deadline(this);
        long ms = ProfileRules.remaining(end, SystemClock.elapsedRealtime());
        if (active && ms > 0) {
            long sec = (ms + 999) / 1000;
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            action.setText(R.string.adb_end);
            status.setText(getString(R.string.adb_time, sec / 60, sec % 60));
            timer.postDelayed(this::render, Math.min(1000L, ms));
            return;
        }
        if (active) stopSession();
        if (DebugPolicy.deadline(this) != 0) {
            status.setText(R.string.adb_retry); action.setText(R.string.adb_end); return;
        }
        boolean locked = DebugPolicy.restricted(this);
        status.setText(locked ? R.string.adb_locked : R.string.adb_other);
        action.setEnabled(locked);
        action.setText(DebugPolicy.exact(this) ? R.string.adb_start : R.string.adb_alarm);
    }
    private void stopSession() {
        active = false;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (!DebugPolicy.close(this)) Toast.makeText(this, R.string.adb_retry, Toast.LENGTH_LONG).show();
    }
    @Override protected void onPause() {
        resumed = false; confirmed = false;
        timer.removeCallbacksAndMessages(null);
        if (active) stopSession();
        super.onPause();
    }
}
