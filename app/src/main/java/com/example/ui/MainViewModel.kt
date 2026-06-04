package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class ScreenState {
    object Selection : ScreenState()
    data class DrawCards(val sign: ZodiacSign, val type: ReadingType) : ScreenState()
    data class ViewReading(
        val sign: ZodiacSign,
        val type: ReadingType,
        val cards: List<TarotCard>,
        val content: String,
        val id: Int = 0 // 0 means new reading, otherwise loaded from history database
    ) : ScreenState()
    object History : ScreenState()
}

class MainViewModel(private val repository: TarotRepository) : ViewModel() {

    private val _screen = MutableStateFlow<ScreenState>(ScreenState.Selection)
    val screen: StateFlow<ScreenState> = _screen.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    val historyList: StateFlow<List<HistoryReading>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun navigateTo(state: ScreenState) {
        _screen.value = state
    }

    fun startReading(sign: ZodiacSign, type: ReadingType) {
        _screen.value = ScreenState.DrawCards(sign, type)
    }

    fun submitReading(sign: ZodiacSign, type: ReadingType, drawnCards: List<TarotCard>) {
        _isAnalyzing.value = true
        _screen.value = ScreenState.ViewReading(sign, type, drawnCards, "占星算力正在编译，吉凶即将重构...")
        viewModelScope.launch {
            try {
                val markdownResult = GeminiRepo.analyzeReading(sign, type, drawnCards)
                
                // Save to history database
                val cardIdsString = drawnCards.joinToString(",") { "${it.id}_${if (it.isUpright) 1 else 0}" }
                val historyEntry = HistoryReading(
                    zodiacId = sign.id,
                    readingType = type.name,
                    drawnCardIds = cardIdsString,
                    responseMarkdown = markdownResult
                )
                repository.insert(historyEntry)

                _screen.value = ScreenState.ViewReading(sign, type, drawnCards, markdownResult)
            } catch (e: Exception) {
                _screen.value = ScreenState.ViewReading(sign, type, drawnCards, "编译出错: 无法与智能核心对齐: ${e.message}\n请检查网络并重试。")
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun loadFromHistory(history: HistoryReading) {
        val sign = ZodiacSign.entries.firstOrNull { it.id == history.zodiacId } ?: ZodiacSign.ARIES
        val type = ReadingType.entries.firstOrNull { it.name == history.readingType } ?: ReadingType.DAILY_LUCK
        
        // Parse drawn cards
        val cards = history.drawnCardIds.split(",").mapNotNull { cardStr ->
            val parts = cardStr.split("_")
            val id = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val isUpright = parts.getOrNull(1)?.toIntOrNull() == 1
            val baseCard = TarotDeck.cards.firstOrNull { it.id == id } ?: return@mapNotNull null
            baseCard.copy(isUpright = isUpright)
        }

        _screen.value = ScreenState.ViewReading(sign, type, cards, history.responseMarkdown, history.id)
    }

    fun deleteHistory(id: Int) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    class Factory(private val repository: TarotRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MainViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
