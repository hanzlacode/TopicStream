package com.brogaming.topicstream.data.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.brogaming.topicstream.data.api.FirebaseApi
import com.brogaming.topicstream.data.api.FirebaseApiImpl
import com.brogaming.topicstream.data.api.YouTubeApiService
import com.brogaming.topicstream.data.db.UserDataDao
import com.brogaming.topicstream.data.db.UserDataDatabase
import com.brogaming.topicstream.data.db.VideoDao
import com.brogaming.topicstream.data.db.VideoDatabase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

//    private const val BASE_URL = "https://www.googleapis.com/youtube/v3/"
//
//    @Singleton
//    @Provides
//    fun provideYouTubeApiService(): YouTubeApiService {
//        return Retrofit.Builder()
//            .baseUrl(BASE_URL)
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//            .create(YouTubeApiService::class.java)
//    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VideoDatabase {
        return Room.databaseBuilder(
                context,
                VideoDatabase::class.java,
                "video_db"
            ).fallbackToDestructiveMigration(false).build()
    }

    @Provides
    fun provideVideoDao(db: VideoDatabase): VideoDao = db.videoDao()

    @Provides
    @Singleton
    fun provideUserDataDatabase(
        @ApplicationContext context: Context
    ): UserDataDatabase {
        return Room.databaseBuilder(
                context,
                UserDataDatabase::class.java,
                "user_data.db"
            ).fallbackToDestructiveMigration(false).build()
    }

    @Provides
    @Singleton
    fun provideUserDataDao(db: UserDataDatabase): UserDataDao = db.userDataDao()

    @Provides
    @Singleton
    fun provideFirebaseApi(): FirebaseApi = FirebaseApiImpl()
}



@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideAuth(): FirebaseAuth = FirebaseAuth.getInstance()

//    @Provides
//    @Singleton
//    fun provideAnalytics(): FirebaseAnalytics = FirebaseAnalytics.getInstance()

    @Provides
    @Singleton
    fun provideCrashlytics(): FirebaseCrashlytics = FirebaseCrashlytics.getInstance()
}