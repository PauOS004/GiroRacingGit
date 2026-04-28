package com.example.giroracing.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.giroracing.data.FirestoreRepository
import com.example.giroracing.model.LeaderboardEntry
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class LeaderboardViewModel(private val firestoreRepository: FirestoreRepository) : ViewModel() {

    var entries by mutableStateOf<List<LeaderboardEntry>>(emptyList())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var userRank by mutableIntStateOf(-1)
        private set

    init {
        viewModelScope.launch {
            firestoreRepository.observeLeaderboard().collectLatest { list ->
                entries = list
                isLoading = false
            }
        }
    }

    fun loadUserRank(uid: String) {
        viewModelScope.launch {
            userRank = firestoreRepository.getUserRank(uid)
        }
    }
}
