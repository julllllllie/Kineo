package es.uam.esalud.kineo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val canal = "kineo_recordatorio"
        val gestor = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= 26) {
            gestor.createNotificationChannel(
                NotificationChannel(canal, "Recordatorios", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val abrir = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pi = PendingIntent.getActivity(context, 0, abrir, PendingIntent.FLAG_IMMUTABLE)

        val notificacion = NotificationCompat.Builder(context, canal)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Kineo")
            .setContentText("¿Has hecho tus ejercicios de hoy?")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        gestor.notify(1, notificacion)
    }
}