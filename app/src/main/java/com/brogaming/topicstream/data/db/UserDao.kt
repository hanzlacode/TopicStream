package com.brogaming.topicstream.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.brogaming.topicstream.data.model.DailyUsageEntity
import com.brogaming.topicstream.data.model.FavoriteEntity
import com.brogaming.topicstream.data.model.HistoryEntity
import com.brogaming.topicstream.data.model.SessionEntity
import com.brogaming.topicstream.data.model.UserEntity
import com.brogaming.topicstream.data.model.VideoStatEntity
import com.brogaming.topicstream.data.model.WatchLaterEntity

@Dao
interface UserDataDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun signupUser(userEntity: UserEntity)

    @Query("SELECT * FROM user LIMIT 1")
    suspend fun getUser(): UserEntity?


    // Watch Later
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addWatchLater(item: WatchLaterEntity)

    @Query("DELETE FROM watch_later WHERE videoId = :id")
    suspend fun removeWatchLater(id: String)

    @Query("SELECT * FROM watch_later ORDER BY addedAt DESC")
    suspend fun getWatchLater(): List<WatchLaterEntity>


    // Favorites
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE videoId = :id")
    suspend fun removeFavorite(id: String)

    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    suspend fun getFavorites(): List<FavoriteEntity>


    // History
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHistory(item: HistoryEntity)

    @Query("SELECT * FROM history ORDER BY lastWatchedAt DESC")
    suspend fun getHistory(): List<HistoryEntity>
    @Query("DELETE FROM history WHERE videoId = :id")
    suspend fun removeHistory(id: String)
    @Query("SELECT * FROM history WHERE videoId = :id")
    suspend fun getHistoryById(id: String): HistoryEntity?

    @Query("""SELECT * FROM history WHERE lastWatchedAt >= :startOfDay ORDER BY lastWatchedAt DESC""")
    suspend fun getHistoryToday(startOfDay: Long): List<HistoryEntity>



    // Daily Usage
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDailyUsage(usage: DailyUsageEntity)

    @Query("SELECT * FROM daily_usage")
    suspend fun getDailyUsage(): List<DailyUsageEntity>

    @Query("""SELECT * FROM daily_usage ORDER BY date DESC LIMIT 7""")
    suspend fun getLast7Days(): List<DailyUsageEntity>

    @Query("SELECT * FROM daily_usage WHERE date = :date LIMIT 1")
    suspend fun getDailyUsageByDate(date: String): DailyUsageEntity?

//    sessions
    @Insert
    suspend fun insertSession(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE date = :date")
    suspend fun getSessionsByDate(date: String): List<SessionEntity>

    @Query("SELECT SUM(endTime - startTime) FROM sessions WHERE date = :date")
    suspend fun getTotalSecondsForDate(date: String): Long?

    // Video Stats
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVideoStats(stats: VideoStatEntity)

    @Query("SELECT * FROM video_stats WHERE videoId = :id")
    suspend fun getStats(id: String): VideoStatEntity?





}
