package com.brogaming.topicstream.data.repository

import android.util.Log
import com.brogaming.topicstream.data.db.UserDataDao
import com.brogaming.topicstream.data.model.DailyUsageEntity
import com.brogaming.topicstream.data.model.FavoriteEntity
import com.brogaming.topicstream.data.model.HistoryEntity
import com.brogaming.topicstream.data.model.SessionEntity
import com.brogaming.topicstream.data.model.UserEntity
import com.brogaming.topicstream.data.model.VideoStatEntity
import com.brogaming.topicstream.data.model.WatchLaterEntity
import jakarta.inject.Inject
import jakarta.inject.Singleton
import java.util.Calendar

@Singleton
class UserDataRepository @Inject constructor(
    private val dao: UserDataDao
) {
    suspend fun signupUser(category:String)
        {
            Log.d("Category","from repo $category")
            dao.signupUser(UserEntity(0, category));

        }
    suspend fun getUser() =  dao.getUser()

    suspend fun addToWatchLater(id: String) =
        dao.addWatchLater(WatchLaterEntity(id))
    suspend fun getWatchLater() = dao.getWatchLater()
    suspend fun removeWatchLater(id: String) = dao.removeWatchLater(id)
    suspend fun addToFavorites(id: String) =
        dao.addFavorite(FavoriteEntity(id))
    suspend fun getFavorites() = dao.getFavorites()
    suspend fun removeFavorites(id: String) = dao.removeFavorite(id)
    suspend fun saveHistory(id: String, second: Float) =
        dao.saveHistory(HistoryEntity(id, second))
    suspend fun removeHistory(id: String) = dao.removeHistory(id)
    suspend fun getHistoryById(id: String) =
        dao.getHistoryById(id)
    suspend fun getHistory() = dao.getHistory()
    suspend fun getTodayHistory(): List<HistoryEntity> {
        return dao.getHistoryToday(getStartOfTodayMillis())
    }


//    suspend fun addWatchTime(date: String, seconds: Long) =
//        dao.saveDailyUsage(DailyUsageEntity(date, seconds))

    suspend fun addWatchTime(date: String, sec: Long) {
        val existing = dao.getDailyUsageByDate(date)
        Log.d("YouTubePlayer", "Update Video Stats. Current: $date ${existing?.watchSeconds}")

        val updated = DailyUsageEntity(
            date = date,
            watchSeconds = (existing?.watchSeconds ?: 0) + sec
        )
        dao.saveDailyUsage(updated)
    }

    suspend fun updateVideoStats(id: String, sec: Long) {
        val current = dao.getStats(id)
        Log.d("YouTubePlayer", "Update Video Stats. Current: $id $current")

        val updated = VideoStatEntity(
            videoId = id,
            totalWatchSeconds = (current?.totalWatchSeconds ?: 0) + sec,
            lastUpdated = System.currentTimeMillis()
        )

        dao.saveVideoStats(updated)
    }

    suspend fun startSession(): Long {
        Log.d("YouTubePlayer", "Sessions started")
        return System.currentTimeMillis()
    }

    suspend fun endSession(startTime: Long) {
        val endTime = System.currentTimeMillis()
        val userCategory = dao.getUser()?.category
        val date = getTodayDate()
        val session = SessionEntity(
            date = date,
            startTime = startTime,
            endTime = endTime,
            category = userCategory ?: "Study"
        )
        dao.insertSession(session)
        Log.d("YouTubePlayer", "Sessions usage: $session")
    }

    suspend fun getTodaySessions(): List<SessionEntity> {
       return dao.getSessionsByDate(getTodayDate())
    }
    suspend fun getTodayUsage(): Long {
        val today = getTodayDate()
        return dao.getTotalSecondsForDate(today) ?: 0L
    }

    suspend fun getLast7Days(): List<DailyUsageEntity> {
        return dao.getLast7Days()
    }

    suspend fun getDailyUsageByDate(date: String): DailyUsageEntity? {
        return dao.getDailyUsageByDate(date)
    }

// --- DASHBOARD FUNCTIONS ---

    suspend fun getTodayMinutes(): Int {
        val today = getTodayDate()
        val usage = dao.getDailyUsageByDate(today)
        return ((usage?.watchSeconds ?: 0L) / 60).toInt()
    }

    suspend fun getWeeklyMinutes(): List<Int> {
        val data = dao.getLast7Days() // DESC (newest first)
        return data.map { (it.watchSeconds / 60).toInt() }
    }

    suspend fun getCategoryBreakdownLast7Days(): List<Pair<String, Int>> {
        val today = java.util.Date()
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd")

        val categoryMap = mutableMapOf<String, Long>()

        for (i in 0 until 7) {
            val cal = java.util.Calendar.getInstance().apply {
                time = today
                add(java.util.Calendar.DATE, -i)
            }
            val date = formatter.format(cal.time)

            val sessions = dao.getSessionsByDate(date)
            sessions.forEach { s ->
                val dur = (s.endTime - s.startTime).coerceAtLeast(0L)
                if (dur > 0) {
                    categoryMap[s.category] = (categoryMap[s.category] ?: 0L) + dur
                }
            }
        }

        val total = categoryMap.values.sum()
        if (total == 0L) {
            return listOf("Study" to 0, "Tech" to 0, "Music" to 0, "Other" to 0)
        }

        val percentageList = categoryMap.map { (cat, sec) ->
            cat to ((sec.toDouble() / total) * 100).toInt()
        }.sortedByDescending { it.second }

        val top3 = percentageList.take(3)
        val others = percentageList.drop(3).sumOf { it.second }

        return if (others > 0) top3 + ("Other" to others) else top3
    }



    fun getStartOfTodayMillis(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getTodayDate(): String {
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return formatter.format(java.util.Date())
    }
}
