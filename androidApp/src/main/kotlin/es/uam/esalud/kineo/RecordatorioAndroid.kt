package es.uam.esalud.kineo

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import es.uam.esalud.kineo.ui.Recordatorio
import java.util.Calendar

class RecordatorioAndroid(private val contexto: Context) : Recordatorio {

    private fun alarma() = contexto.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun pendingIntent(): PendingIntent =
        PendingIntent.getBroadcast(
            contexto, 0, Intent(contexto, RecordatorioReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    override fun programarEnSegundos(segundos: Int) {
        alarma().setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + segundos * 1000L,
            pendingIntent()
        )
    }

    override fun programarHora(hora: Int, minuto: Int) {
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hora)
            set(Calendar.MINUTE, minuto)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_MONTH, 1)
        }
        alarma().setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.timeInMillis, pendingIntent())
    }

    override fun cancelar() {
        alarma().cancel(pendingIntent())
    }
}