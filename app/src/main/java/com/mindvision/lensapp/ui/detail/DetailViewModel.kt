package com.mindvision.lensapp.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindvision.lensapp.domain.model.LensProduct
import com.mindvision.lensapp.domain.repository.LensRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: LensRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val lensId: Long = savedStateHandle.get<Long>("lensId") ?: 0L

    val lens = repository.getLensById(lensId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null as LensProduct?)

    fun toggleFavorite() {
        viewModelScope.launch { repository.toggleFavorite(lensId) }
    }
}
