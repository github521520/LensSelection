package com.mindvision.lensapp.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindvision.lensapp.data.local.SeedData
import com.mindvision.lensapp.domain.model.SensorSize
import com.mindvision.lensapp.domain.repository.LensRepository
import com.mindvision.lensapp.domain.usecase.LensCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class CalcMode(val label: String) {
    FOCAL("求焦距"),
    WORKING_DISTANCE("求工作距离"),
    FIELD_OF_VIEW("求视野")
}

data class CalculatorUiState(
    val mode: CalcMode = CalcMode.FOCAL,
    val sensors: List<SensorSize> = emptyList(),
    val selectedSensor: SensorSize? = null,
    val fovDirection: FovDirection = FovDirection.HORIZONTAL,
    val workingDistance: String = "",
    val fieldOfView: String = "",
    val focalLength: String = "",
    val pixelCount: String = "",
    val result: CalcResult? = null,
    val errorMessage: String? = null
)

enum class FovDirection(val label: String) { HORIZONTAL("水平"), VERTICAL("垂直"), DIAGONAL("对角") }

data class CalcResult(
    val focalLengthMm: Double?,
    val workingDistanceMm: Double?,
    val fieldOfViewMm: Double?,
    val magnification: Double,
    val pixelPrecisionMm: Double?,
    val usedSensorMm: Double,
    val sensorSpec: String
)

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val repository: LensRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CalculatorUiState())
    val state = _state.asStateFlow()

    init {
        // 使用内嵌的传感器表作为默认数据，数据库异步加载完成后也能同步过来
        val defaults = SeedData.sensorSizes.map {
            SensorSize(it.spec, it.width, it.height, it.diagonal, it.aspectRatio)
        }
        _state.update { it.copy(sensors = defaults, selectedSensor = defaults.firstOrNull { s -> s.spec == "2/3″" } ?: defaults.firstOrNull()) }
        viewModelScope.launch {
            repository.getAllSensors().collect { list ->
                if (list.isNotEmpty()) {
                    _state.update { s ->
                        s.copy(
                            sensors = list,
                            selectedSensor = s.selectedSensor ?: list.firstOrNull { it.spec == "2/3″" } ?: list.firstOrNull()
                        )
                    }
                }
            }
        }
    }

    fun selectMode(mode: CalcMode) = _state.update { it.copy(mode = mode, result = null, errorMessage = null) }
    fun selectSensor(s: SensorSize) = _state.update { it.copy(selectedSensor = s) }
    fun selectFovDirection(d: FovDirection) = _state.update { it.copy(fovDirection = d) }
    fun setWorkingDistance(v: String) = _state.update { it.copy(workingDistance = v, errorMessage = null) }
    fun setFieldOfView(v: String) = _state.update { it.copy(fieldOfView = v, errorMessage = null) }
    fun setFocalLength(v: String) = _state.update { it.copy(focalLength = v, errorMessage = null) }
    fun setPixelCount(v: String) = _state.update { it.copy(pixelCount = v) }

    fun calculate() {
        val s = _state.value
        val sensor = s.selectedSensor ?: return
        val sensorMm = when (s.fovDirection) {
            FovDirection.HORIZONTAL -> sensor.width
            FovDirection.VERTICAL -> sensor.height
            FovDirection.DIAGONAL -> sensor.diagonal
        }
        try {
            val result = when (s.mode) {
                CalcMode.FOCAL -> {
                    val wd = s.workingDistance.toDouble()
                    val fov = s.fieldOfView.toDouble()
                    val f = LensCalculator.calcFocalLength(wd, fov, sensorMm)
                    CalcResult(
                        focalLengthMm = f,
                        workingDistanceMm = wd,
                        fieldOfViewMm = fov,
                        magnification = LensCalculator.calcMagnification(sensorMm, fov),
                        pixelPrecisionMm = s.pixelCount.toIntOrNull()?.let { if (it > 0) fov / it else null },
                        usedSensorMm = sensorMm,
                        sensorSpec = sensor.spec
                    )
                }
                CalcMode.WORKING_DISTANCE -> {
                    val f = s.focalLength.toDouble()
                    val fov = s.fieldOfView.toDouble()
                    val wd = LensCalculator.calcWorkingDistance(f, fov, sensorMm)
                    CalcResult(
                        focalLengthMm = f,
                        workingDistanceMm = wd,
                        fieldOfViewMm = fov,
                        magnification = LensCalculator.calcMagnification(sensorMm, fov),
                        pixelPrecisionMm = s.pixelCount.toIntOrNull()?.let { if (it > 0) fov / it else null },
                        usedSensorMm = sensorMm,
                        sensorSpec = sensor.spec
                    )
                }
                CalcMode.FIELD_OF_VIEW -> {
                    val f = s.focalLength.toDouble()
                    val wd = s.workingDistance.toDouble()
                    val fov = LensCalculator.calcFieldOfView(f, wd, sensorMm)
                    CalcResult(
                        focalLengthMm = f,
                        workingDistanceMm = wd,
                        fieldOfViewMm = fov,
                        magnification = LensCalculator.calcMagnification(sensorMm, fov),
                        pixelPrecisionMm = s.pixelCount.toIntOrNull()?.let { if (it > 0) fov / it else null },
                        usedSensorMm = sensorMm,
                        sensorSpec = sensor.spec
                    )
                }
            }
            _state.update { it.copy(result = result, errorMessage = null) }
        } catch (e: NumberFormatException) {
            _state.update { it.copy(errorMessage = "请输入有效的数值") }
        } catch (e: IllegalArgumentException) {
            _state.update { it.copy(errorMessage = e.message ?: "输入无效") }
        }
    }
}
