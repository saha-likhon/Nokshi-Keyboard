package com.likhon.nokshikeyboard

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.likhon.nokshikeyboard.core.settings.KeyboardSettings
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** Prayer times computed on-device (Karachi method, Hanafi Asr), notifications OFF by default. */
object PrayerTimes {
    data class Prayer(val nameBn: String, val nameEn: String, val time: LocalDateTime)

    val CITIES = listOf(
        Triple("ঢাকা", 23.8103, 90.4125),
        Triple("নালিতাবাড়ী", 25.0833, 90.2000),
        Triple("শেরপুর", 25.0167, 90.0167),
        Triple("ময়মনসিংহ", 24.7500, 90.4000),
        Triple("চট্টগ্রাম", 22.3569, 91.7832),
        Triple("খুলনা", 22.8456, 89.5403),
        Triple("রাজশাহী", 24.3745, 88.6042),
        Triple("সিলেট", 24.9045, 91.8611),
        Triple("বরিশাল", 22.7010, 90.3535),
        Triple("রংপুর", 25.7439, 89.2752),
        Triple("কুমিল্লা", 23.4607, 91.1809),
    )

    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)
    private fun fixHour(h: Double): Double { var x = h % 24; if (x < 0) x += 24; return x }

    /** Standard solar calculation; returns Fajr, Dhuhr, Asr, Maghrib, Isha local times. */
    fun forDate(date: LocalDate, lat: Double, lon: Double, zone: ZoneId = ZoneId.systemDefault()): List<Prayer> {
        val jd = date.toEpochDay() + 2415018.5 - lon / (15 * 24.0)
        val d = jd - 2451545.0
        val g = fixHour(357.529 + 0.98560028 * d)
        val q = fixHour(280.459 + 0.98564736 * d)
        val l = fixHour(q + 1.915 * sin(rad(g)) + 0.020 * sin(rad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l)))) / 15)
        val decl = deg(asin(sin(rad(e)) * sin(rad(l))))
        val eqt = q / 15 - ra
        val tzHours = zone.rules.getOffset(date.atTime(12, 0)).totalSeconds / 3600.0
        val noon = fixHour(12 + tzHours - lon / 15 - eqt)
        fun hourAngle(angle: Double): Double {
            val cosH = (-sin(rad(angle)) - sin(rad(decl)) * sin(rad(lat))) / (cos(rad(decl)) * cos(rad(lat)))
            return deg(acos(cosH.coerceIn(-1.0, 1.0))) / 15
        }
        fun asrHour(factor: Double): Double {
            val angle = -deg(atan(1 / (factor + tan(rad(kotlin.math.abs(lat - decl))))))
            return noon + hourAngle(angle)
        }
        fun at(h: Double): LocalDateTime {
            val totalMinutes = (fixHour(h) * 60).toInt()
            return date.atTime(totalMinutes / 60 % 24, totalMinutes % 60)
        }
        return listOf(
            Prayer("ফজর", "Fajr", at(noon - hourAngle(18.0))),
            Prayer("যোহর", "Dhuhr", at(noon)),
            Prayer("আসর", "Asr", at(asrHour(2.0))),
            Prayer("মাগরিব", "Maghrib", at(noon + hourAngle(0.833))),
            Prayer("এশা", "Isha", at(noon + hourAngle(18.0))),
        )
    }

    fun next(now: LocalDateTime, lat: Double, lon: Double): Prayer =
        (forDate(now.toLocalDate(), lat, lon) + forDate(now.toLocalDate().plusDays(1), lat, lon))
            .first { it.time.isAfter(now) }
}

object PrayerNotifications {
    private const val CHANNEL = "prayer"
    private const val REQUEST = 7701

    fun location(context: Context, settings: KeyboardSettings): Pair<Double, Double> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val loc = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
                .firstNotNullOfOrNull { p -> runCatching { lm?.getLastKnownLocation(p) }.getOrNull() }
            if (loc != null) return loc.latitude to loc.longitude
        }
        return settings.prayerLat to settings.prayerLon
    }

    fun schedule(context: Context, settings: KeyboardSettings) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PrayerReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, REQUEST, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (!settings.prayerNotifications) { alarm.cancel(pending); return }
        val (lat, lon) = location(context, settings)
        val next = PrayerTimes.next(LocalDateTime.now(), lat, lon)
        val trigger = next.time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val fire = Intent(context, PrayerReceiver::class.java).putExtra("prayer", next.nameBn)
        val firePending = PendingIntent.getBroadcast(
            context, REQUEST, fire,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, firePending)
        }
    }

    fun notify(context: Context, prayerBn: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "নামাজের সময়", NotificationManager.IMPORTANCE_DEFAULT),
        )
        val open = PendingIntent.getActivity(
            context, REQUEST, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("${prayerBn}ের নামাজের সময় হয়েছে")
            .setContentText("নামাজের সময় হয়েছে, নামাজ পড়ুন")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { manager.notify(REQUEST, notification) }
    }
}

class PrayerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        intent.getStringExtra("prayer")?.let { PrayerNotifications.notify(context, it) }
        // Schedule the next prayer (also after boot, when no prayer extra is present).
        val pending = goAsync()
        Thread {
            runCatching {
                val repo = com.likhon.nokshikeyboard.core.settings.KeyboardSettingsRepository(
                    androidx.datastore.preferences.core.PreferenceDataStoreFactory.create {
                        java.io.File(context.filesDir, "datastore/keyboard_settings.preferences_pb")
                    },
                )
                val settings = kotlinx.coroutines.runBlocking { repo.settings.first() }
                PrayerNotifications.schedule(context, settings)
            }
            pending.finish()
        }.start()
    }
}
