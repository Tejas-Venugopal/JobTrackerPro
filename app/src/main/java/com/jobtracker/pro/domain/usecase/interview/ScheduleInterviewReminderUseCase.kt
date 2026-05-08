package com.jobtracker.pro.domain.usecase.interview

import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.jobtracker.pro.data.worker.InterviewReminderWorker
import com.jobtracker.pro.domain.model.Interview
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Schedules a WorkManager one-time reminder 1 hour before the interview.
 * Uses unique work keyed on the interview ID so rescheduling replaces the old reminder.
 */
class ScheduleInterviewReminderUseCase @Inject constructor(
    private val workManager: WorkManager
) {
    operator fun invoke(interview: Interview, companyName: String) {
        val delayMillis = interview.dateTimeMillis - System.currentTimeMillis() - TimeUnit.HOURS.toMillis(1)
        if (delayMillis <= 0) return // Too late to remind

        val inputData = Data.Builder()
            .putLong(InterviewReminderWorker.KEY_INTERVIEW_ID, interview.id)
            .putString(InterviewReminderWorker.KEY_COMPANY_NAME, companyName)
            .putString(InterviewReminderWorker.KEY_INTERVIEW_TYPE, interview.type)
            .putLong(InterviewReminderWorker.KEY_INTERVIEW_TIME, interview.dateTimeMillis)
            .build()

        val request = OneTimeWorkRequestBuilder<InterviewReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag(InterviewReminderWorker.TAG)
            .build()

        workManager.enqueueUniqueWork(
            "interview_reminder_${interview.id}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
