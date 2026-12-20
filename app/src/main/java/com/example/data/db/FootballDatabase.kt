package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CareerEntity
import com.example.data.model.ClubEntity
import com.example.data.model.DatabaseMetaEntity
import com.example.data.model.FixtureEntity
import com.example.data.model.MatchEventEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.PlayerMatchStatEntity
import com.example.data.model.SeasonArchiveEntity
import com.example.data.model.SeasonAwardEntity

@Database(
    entities = [
        CareerEntity::class,
        ClubEntity::class,
        PlayerEntity::class,
        FixtureEntity::class,
        MatchEventEntity::class,
        PlayerMatchStatEntity::class,
        SeasonAwardEntity::class,
        SeasonArchiveEntity::class,
        DatabaseMetaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FootballDatabase : RoomDatabase() {
    abstract fun footballDao(): FootballDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE clubs ADD COLUMN squadComplete INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE clubs ADD COLUMN dataSource TEXT NOT NULL DEFAULT 'Bundled 2026/27 Verified Seed'")
                db.execSQL("ALTER TABLE clubs ADD COLUMN lastUpdatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `database_meta` (
                        `id` INTEGER NOT NULL,
                        `sourceName` TEXT NOT NULL,
                        `lastUpdatedAt` INTEGER NOT NULL,
                        `seasonLabel` TEXT NOT NULL,
                        `lastSyncMessage` TEXT NOT NULL,
                        `totalClubs` INTEGER NOT NULL,
                        `totalPlayers` INTEGER NOT NULL,
                        `completeClubs` INTEGER NOT NULL,
                        `incompleteClubs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: FootballDatabase? = null

        fun getInstance(context: Context): FootballDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FootballDatabase::class.java,
                    "football_universe.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
