package com.example.santepriceindex.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.santepriceindex.model.Commodity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommodityDao {

    @Query("SELECT * FROM commodities ORDER BY name ASC")
    fun getAllCommodities(): Flow<List<Commodity>>

    @Query("SELECT * FROM commodities WHERE name LIKE '%' || :search || '%'")
    fun searchCommodities(search: String): Flow<List<Commodity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(commodities: List<Commodity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(commodity: Commodity)

    @Delete
    suspend fun delete(commodity: Commodity)

    @Query("DELETE FROM commodities")
    suspend fun deleteAll()
}