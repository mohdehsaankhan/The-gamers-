package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.GamersDao
import com.example.data.entities.UserEntity
import com.example.data.entities.TournamentEntity
import com.example.data.entities.MatchEntity
import com.example.data.entities.PaymentEntity
import com.example.data.entities.AntiCheatReportEntity
import com.example.data.entities.TournamentNotificationEntity

@Database(
    entities = [
        UserEntity::class,
        TournamentEntity::class,
        MatchEntity::class,
        PaymentEntity::class,
        AntiCheatReportEntity::class,
        TournamentNotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class GamersDatabase : RoomDatabase() {
    abstract fun gamersDao(): GamersDao

    companion object {
        @Volatile
        private var INSTANCE: GamersDatabase? = null

        fun getDatabase(context: Context): GamersDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GamersDatabase::class.java,
                    "gamers_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
