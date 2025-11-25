package com.brogaming.topicstream.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.brogaming.topicstream.data.model.DailyUsageEntity
import com.brogaming.topicstream.data.model.FavoriteEntity
import com.brogaming.topicstream.data.model.HistoryEntity
import com.brogaming.topicstream.data.model.SessionEntity
import com.brogaming.topicstream.data.model.VideoStatEntity
import com.brogaming.topicstream.data.model.WatchLaterEntity
import com.brogaming.topicstream.data.model.UserEntity

@Database(
    entities = [
        WatchLaterEntity::class,
        FavoriteEntity::class,
        HistoryEntity::class,
        DailyUsageEntity::class,
        SessionEntity::class,
        VideoStatEntity::class,
        UserEntity::class
    ],
    version = 4
)
abstract class UserDataDatabase : RoomDatabase() {
    abstract fun userDataDao(): UserDataDao
}

