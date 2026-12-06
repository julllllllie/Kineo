package es.uam.esalud.kineo.ui

import android.Manifest
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.RequiresPermission

actual class Avisador actual constructor() {
    @RequiresPermission(Manifest.permission.VIBRATE)
    actual fun avisar() {
        try {
            val tono = RingtoneManager.getRingtone(
                contextoApp,
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            )
            tono.play()
            val vibrador = contextoApp.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) {
                vibrador.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION") vibrador.vibrate(500)
            }
        } catch (e: Exception) {
            // Sin aviso, pero sin cerrar la app
        }
    }
}