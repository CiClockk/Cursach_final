package com.example.cursach_final.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface CardDao {

    @Query("SELECT * FROM cards ORDER BY id DESC")
    fun getAllCards(): LiveData<List<NewCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: NewCard)

    @Query("UPDATE cards SET nextWateringTime = :nextTime WHERE id = :cardId")
    suspend fun updateNextWateringTime(cardId: Int, nextTime: Long)

    @Update
    suspend fun updateCard(card: NewCard)

    @Delete
    suspend fun deleteCard(card: NewCard)

    @Query("SELECT * FROM cards WHERE id = :cardId LIMIT 1")
    suspend fun getCardById(cardId: Int): NewCard?
}
