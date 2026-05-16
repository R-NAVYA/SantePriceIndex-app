package com.example.santepriceindex.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.santepriceindex.model.CalculationHistory
import com.example.santepriceindex.model.Commodity

@Database(
    entities = [Commodity::class, CalculationHistory::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun commodityDao(): CommodityDao
    abstract fun calculationHistoryDao(): CalculationHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sante_price_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}