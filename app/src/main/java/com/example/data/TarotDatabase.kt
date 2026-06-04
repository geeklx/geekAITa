package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "history_readings")
data class HistoryReading(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val zodiacId: String,
    val readingType: String,
    val drawnCardIds: String, // Comma separated elements "cardId_isUpright" (isUpright is 1 or 0), e.g., "0_1,2_0"
    val responseMarkdown: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_readings ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<HistoryReading>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(reading: HistoryReading)

    @Query("DELETE FROM history_readings WHERE id = :id")
    suspend fun deleteHistoryById(id: Int)

    @Query("DELETE FROM history_readings")
    suspend fun clearHistory()
}

@Database(entities = [HistoryReading::class], version = 1, exportSchema = false)
abstract class TarotDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: TarotDatabase? = null

        fun getDatabase(context: Context): TarotDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TarotDatabase::class.java,
                    "tarot_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class TarotRepository(private val dao: HistoryDao) {
    val allHistory: Flow<List<HistoryReading>> = dao.getAllHistory()

    suspend fun insert(reading: HistoryReading) {
        dao.insertHistory(reading)
    }

    suspend fun delete(id: Int) {
        dao.deleteHistoryById(id)
    }

    suspend fun clearAll() {
        dao.clearHistory()
    }
}
