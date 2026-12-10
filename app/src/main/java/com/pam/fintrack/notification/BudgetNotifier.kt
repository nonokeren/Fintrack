package com.pam.fintrack.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pam.fintrack.MainActivity
import com.pam.fintrack.R
import com.pam.fintrack.data.local.AppPrefs
import com.pam.fintrack.data.model.BudgetLevel
import com.pam.fintrack.data.model.persenTerpakai
import com.pam.fintrack.ui.budget.rupiah

object BudgetNotifier {
    private const val CHANNEL_ANGGARAN = "anggaran"
    private const val CHANNEL_PENGINGAT = "pengingat"
    private const val ID_PENGINGAT = 9000

    const val EXTRA_BUKA = "buka"
    const val EXTRA_KATEGORI = "kategori"
    const val BUKA_ANGGARAN = "anggaran"
    const val BUKA_ATUR = "atur"
    const val BUKA_CATAT = "catat"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ANGGARAN, "Peringatan anggaran", NotificationManager.IMPORTANCE_HIGH)
                    .apply { description = "Muncul saat anggaran kategori hampir habis atau terlewat" }
            )
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_PENGINGAT, "Pengingat mencatat", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "Pengingat harian untuk mencatat pengeluaran" }
            )
        }
    }

    private fun bolehKirim(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun bukaLayar(context: Context, requestCode: Int, buka: String, categoryId: String? = null): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_BUKA, buka)
            putExtra(EXTRA_KATEGORI, categoryId)
        }
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun notifyIfNeeded(
        context: Context,
        categoryId: String,
        categoryName: String,
        level: BudgetLevel,
        used: Long,
        limit: Long
    ) {
        val prefs = AppPrefs(context)
        val (title, text) = when (level) {
            BudgetLevel.TERLEWAT -> {
                if (!prefs.notifTerlewat) return
                "Anggaran $categoryName sudah lewat" to
                    "Terpakai ${rupiah(used)} dari batas ${rupiah(limit)}. " +
                    "Ambil dari kategori lain atau kurangi jajan minggu ini."
            }
            BudgetLevel.HAMPIR_HABIS -> {
                if (!prefs.notifHampirHabis) return
                "Anggaran $categoryName hampir habis" to
                    "Sisa ${rupiah(limit - used)} (${persenTerpakai(used, limit)}% terpakai)."
            }
            BudgetLevel.AMAN -> return
        }
        if (!bolehKirim(context)) return

        val notifId = (categoryId.hashCode() and 0x0FFFFFFF) * 4
        val notification = NotificationCompat.Builder(context, CHANNEL_ANGGARAN)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(bukaLayar(context, notifId, BUKA_ANGGARAN))
            .addAction(0, "Lihat anggaran", bukaLayar(context, notifId + 1, BUKA_ANGGARAN))
            .addAction(0, "Atur batas", bukaLayar(context, notifId + 2, BUKA_ATUR, categoryId))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    fun notifyPengingat(context: Context) {
        if (!bolehKirim(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_PENGINGAT)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Sudah catat pengeluaran hari ini?")
            .setContentText("Catat sekarang supaya anggaranmu tetap akurat.")
            .setContentIntent(bukaLayar(context, ID_PENGINGAT, BUKA_CATAT))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(ID_PENGINGAT, notification)
    }
}
