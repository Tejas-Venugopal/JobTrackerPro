package com.jobtracker.pro.data.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * WorkManager worker that fires a local notification to remind the user
 * of an upcoming interview. Scheduled by [ScheduleInterviewReminderUseCase].
 */
@HiltWorker
class InterviewReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val companyName = inputData.getString(KEY_COMPANY_NAME) ?: "Unknown Company"
        val interviewType = inputData.getString(KEY_INTERVIEW_TYPE) ?: "Interview"
        val interviewTime = inputData.getLong(KEY_INTERVIEW_TIME, 0L)

        val timeFormatted = SimpleDateFormat("h:mm a", Locale.getDefault())
            .format(Date(interviewTime))

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel (required for Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Interview Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for upcoming job interviews"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Interview Reminder")
            .setContentText("$interviewType at $companyName — $timeFormatted")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Your $interviewType interview at $companyName is coming up at $timeFormatted. Good luck! 🎯")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val interviewId = inputData.getLong(KEY_INTERVIEW_ID, 0L)
        notificationManager.notify(interviewId.toInt(), notification)

        return Result.success()
    }

    companion object {
        const val TAG = "interview_reminder"
        const val CHANNEL_ID = "interview_reminders"
        const val KEY_INTERVIEW_ID = "interview_id"
        const val KEY_COMPANY_NAME = "company_name"
        const val KEY_INTERVIEW_TYPE = "interview_type"
        const val KEY_INTERVIEW_TIME = "interview_time"
    }
}
