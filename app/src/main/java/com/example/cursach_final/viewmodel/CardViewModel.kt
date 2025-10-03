package com.example.cursach_final.viewmodel

import androidx.lifecycle.*
import com.example.cursach_final.data.CardRepository
import com.example.cursach_final.data.NewCard
import kotlinx.coroutines.launch

class CardViewModel(private val repository: CardRepository) : ViewModel() {

    val allCards: LiveData<List<NewCard>> = repository.allCards

    fun insert(card: NewCard) = viewModelScope.launch {
        repository.insert(card)
    }

    fun update(card: NewCard) = viewModelScope.launch {
        repository.update(card)
    }

    fun delete(card: NewCard) = viewModelScope.launch {
        repository.delete(card)
    }

    fun getCardById(id: Int): LiveData<NewCard?> {
        val result = MutableLiveData<NewCard?>()
        viewModelScope.launch {
            result.postValue(repository.getCardById(id))
        }
        return result
    }
}
