package com.example.cursach_final.data

import androidx.lifecycle.LiveData

class CardRepository(private val cardDao: CardDao) {

    val allCards: LiveData<List<NewCard>> = cardDao.getAllCards()

    suspend fun insert(card: NewCard) {
        cardDao.insertCard(card)
    }

    suspend fun updateNextWateringTime(cardId: Int, nextTime: Long) {
       cardDao.updateNextWateringTime(cardId, nextTime)
    }

    suspend fun update(card: NewCard) {
        cardDao.updateCard(card)
    }

    suspend fun delete(card: NewCard) {
        cardDao.deleteCard(card)
    }

    suspend fun getCardById(id: Int): NewCard? {
        return cardDao.getCardById(id)
    }
}

