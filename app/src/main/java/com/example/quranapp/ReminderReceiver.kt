package com.example.quranapp

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withTranslation
import com.example.R

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, 1001)
        val rawTitle = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TITLE)
            ?: context.getString(R.string.app_name)
        val hour = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_HOUR, -1)
        val minute = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_MINUTE, -1)

        // Reschedule for the next day so recurring offline reminders continue automatically
        val storedReminder = PrefsRepository(context).getReminders().firstOrNull { it.id == reminderId }
        if (storedReminder != null && storedReminder.enabled) {
            ReminderScheduler.scheduleReminder(context, storedReminder, forceNextDay = true)
        } else if (hour in 0..23 && minute in 0..59 && storedReminder == null) {
            // Fallback reschedule if triggered from an active intent
            val fallback = QuranReminder(reminderId, rawTitle, hour, minute, true)
            ReminderScheduler.scheduleReminder(context, fallback, forceNextDay = true)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ReminderScheduler.createNotificationChannel(context)

        val openReaderIntent = Intent(context, ReaderActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            reminderId,
            openReaderIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = context.getString(R.string.notification_body_default)
        val nastaleeqBitmap = renderNastaleeqNotificationBanner(context, rawTitle, bodyText)
        val remoteViews = RemoteViews(context.packageName, R.layout.notification_nastaleeq).apply {
            setImageViewBitmap(R.id.notification_nastaleeq_banner, nastaleeqBitmap)
        }

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_quran)
            .setColor(ContextCompat.getColor(context, R.color.emerald_primary))
            .setContentTitle(rawTitle)
            .setContentText(bodyText)
            .setCustomContentView(remoteViews)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(reminderId, notification)
        }
    }

    private fun renderNastaleeqNotificationBanner(
        context: Context,
        title: String,
        subtitle: String
    ): Bitmap {
        val width = 820
        val height = 148
        val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.TRANSPARENT)

        val typeface: Typeface = runCatching {
            ResourcesCompat.getFont(context, R.font.jameel_noori_nastaleeq)
        }.getOrNull() ?: Typeface.DEFAULT

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 42f
            color = ContextCompat.getColor(context, R.color.emerald_primary)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 31f
            color = "#445049".toColorInt()
        }

        val titleLayout = StaticLayout.Builder
            .obtain(title, 0, title.length, titlePaint, width - 16)
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .setMaxLines(1)
            .build()
        canvas.withTranslation(8f, 4f) {
            titleLayout.draw(this)
        }

        val subtitleLayout = StaticLayout.Builder
            .obtain(subtitle, 0, subtitle.length, subtitlePaint, width - 16)
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .setMaxLines(1)
            .build()
        canvas.withTranslation(8f, 76f) {
            subtitleLayout.draw(this)
        }

        return bitmap
    }
}
