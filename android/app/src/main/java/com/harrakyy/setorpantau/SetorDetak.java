package com.harrakyy.setorpantau;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

/**
 * Tiap ±10 menit walau app tertutup: kabari web bahwa HP ini hidup (Protokol Setor §4) dan kirim ulang uang masuk
 * yang tadi gagal karena sinyal. Dijadwalkan lagi setiap proses mulai, termasuk setelah HP dinyalakan ulang
 * (Android menghidupkan service pembaca notifikasi).
 */
public class SetorDetak extends BroadcastReceiver {
    private static final long JEDA = 10 * 60_000L;

    static void jadwalkan(Context ctx) {
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 0, new Intent(ctx, SetorDetak.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        // AllowWhileIdle: tetap jalan (lebih jarang) saat HP lama tidak disentuh; tidak butuh izin tambahan
        ctx.getSystemService(AlarmManager.class).setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + JEDA, pi);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        jadwalkan(ctx);
        PendingResult selesai = goAsync();
        ((SetorApp) ctx.getApplicationContext()).detak(selesai::finish);
    }
}
