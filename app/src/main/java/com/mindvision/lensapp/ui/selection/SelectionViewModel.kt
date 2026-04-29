package com.mindvision.lensapp.ui.selection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindvision.lensapp.domain.model.LensProduct
import com.mindvision.lensapp.domain.repository.LensRepository
import com.mindvision.lensapp.domain.usecase.RecommendLensesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.hypot

data class SelectionUiState(
    val query: String = "",
    val selectedSeries: Set<String> = emptySet(),
    val selectedMounts: Set<String> = emptySet(),
    val selectedSensors: Set<String> = emptySet(),
    val focalMin: Float = 0f,
    val focalMax: Float = 200f,
    val focalRangeMin: Float = 0f,
    val focalRangeMax: Float = 200f,
    val workingDistance: Double? = null,
    val allSeries: List<String> = emptyList(),
    val allMounts: List<String> = emptyList(),
    val allSensors: List<String> = emptyList(),
    val targetFocalLength: Double? = null,
    val targetSensorDiagonal: Double? = null
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class SelectionViewModel @Inject constructor(
    private val repository: LensRepository,
    private val recommend: RecommendLensesUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _ui = MutableStateFlow(SelectionUiState())
    val ui = _ui.asStateFlow()

    init {
        // 读取来自计算器的参数
        val focal = savedStateHandle.get<String>("focal")?.toDoubleOrNull()
        val sensorW = savedStateHandle.get<String>("sensorW")?.toDoubleOrNull()
        val sensorH = savedStateHandle.get<String>("sensorH")?.toDoubleOrNull()
        val wd = savedStateHandle.get<String>("wd")?.toDoubleOrNull()
        val diag = if (sensorW != null && sensorH != null) hypot(sensorW, sensorH) else null
        val initialFocalRange = focal?.let {
            val min = (it * 0.5).toFloat().coerceAtLeast(0f)
            val max = (it * 1.5).toFloat()
            min to max
        }
        _ui.update { s ->
            s.copy(
                workingDistance = wd,
                targetFocalLength = focal,
                targetSensorDiagonal = diag,
                focalMin = initialFocalRange?.first ?: s.focalMin,
                focalMax = initialFocalRange?.second ?: s.focalMax
            )
        }

        viewModelScope.launch {
            repository.getAllSeries().collect { list ->
                _ui.update { it.copy(allSeries = list) }
            }
        }
        viewModelScope.launch {
            repository.getAllMounts().collect { list ->
                _ui.update { it.copy(allMounts = list) }
            }
        }
        viewModelScope.launch {
            repository.getAllSensorSizes().collect { list ->
                _ui.update { it.copy(allSensors = list) }
            }
        }
    }

    val results = _ui
        .debounce(120)
        .flatMapLatest { s ->
            repository.filterLenses(
                series = s.selectedSeries.toList(),
                mounts = s.selectedMounts.toList(),
                sensorSizes = s.selectedSensors.toList(),
                focalMin = if (s.focalMin > s.focalRangeMin) s.focalMin.toDouble() else null,
                focalMax = if (s.focalMax < s.focalRangeMax) s.focalMax.toDouble() else null,
                workingDistance = s.workingDistance,
                query = s.query
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 给结果附加匹配分（如果来自计算器带了目标焦距） */
    fun rank(list: List<LensProduct>): List<Pair<LensProduct, Double?>> {
        val s = _ui.value
        val target = s.targetFocalLength
        val diag = s.targetSensorDiagonal ?: 0.0
        return if (target == null) {
            list.map { it to null }
        } else {
            recommend(
                targetFocalLength = target,
                targetWorkingDistance = s.workingDistance,
                cameraSensorDiagonal = diag,
                preferredMount = null,
                allLenses = list
            ).map { it.lens to it.score }
        }
    }

    fun setQuery(q: String) = _ui.update { it.copy(query = q) }
    fun toggleSeries(s: String) = _ui.update { st -> st.copy(selectedSeries = st.selectedSeries.toggle(s)) }
    fun toggleMount(m: String) = _ui.update { st -> st.copy(selectedMounts = st.selectedMounts.toggle(m)) }
    fun toggleSensor(v: String) = _ui.update { st -> st.copy(selectedSensors = st.selectedSensors.toggle(v)) }
    fun setFocalRange(min: Float, max: Float) = _ui.update { it.copy(focalMin = min, focalMax = max) }
    fun clearFilters() = _ui.update {
        it.copy(
            query = "",
            selectedSeries = emptySet(),
            selectedMounts = emptySet(),
            selectedSensors = emptySet(),
            focalMin = it.focalRangeMin,
            focalMax = it.focalRangeMax,
            workingDistance = null,
            targetFocalLength = null
        )
    }

    private fun <T> Set<T>.toggle(v: T): Set<T> =
        if (contains(v)) this - v else this + v
}
