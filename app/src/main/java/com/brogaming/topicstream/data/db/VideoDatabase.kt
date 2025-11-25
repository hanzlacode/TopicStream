package com.brogaming.topicstream.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.brogaming.topicstream.data.db.Converters
import com.brogaming.topicstream.data.model.VideoEntity

@Database(entities = [VideoEntity::class], version = 4)
@TypeConverters(Converters::class)
abstract class VideoDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
}
