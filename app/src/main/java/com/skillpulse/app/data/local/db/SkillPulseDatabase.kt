package com.skillpulse.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EnrolledSkillEntity::class,
        RecentActivityEntity::class,
        StudySessionEntity::class,
        CommentEntity::class,
        BookmarkEntity::class,
        ReportEntity::class,
        GlossaryCacheEntity::class,
        ArticleCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SkillPulseDatabase : RoomDatabase() {
    abstract fun skillProgressDao(): SkillProgressDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun communityDao(): CommunityDao
    abstract fun cacheDao(): CacheDao

    companion object {
        @Volatile
        private var INSTANCE: SkillPulseDatabase? = null

        fun getInstance(context: Context): SkillPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SkillPulseDatabase::class.java,
                    "skillpulse_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
