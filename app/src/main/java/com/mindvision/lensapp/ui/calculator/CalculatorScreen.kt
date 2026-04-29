package com.mindvision.lensapp.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindvision.lensapp.domain.model.SensorSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onViewMatches: (focal: Double?, sensorW: Double?, sensorH: Double?, wd: Double?) -> Unit,
    viewModel: CalculatorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("镜头参数计算器") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 模式切换
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                CalcMode.values().forEachIndexed { i, mode ->
                    SegmentedButton(
                        selected = state.mode == mode,
                        onClick = { viewModel.selectMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = CalcMode.values().size)
                    ) { Text(mode.label) }
                }
            }

            // 传感器选择
            SensorDropdown(
                sensors = state.sensors,
                selected = state.selectedSensor,
                onSelect = viewModel::selectSensor
            )

            // 视野方向
            Column {
                Text("视野方向", style = MaterialTheme.typography.bodySmall)
                Row(
                    Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FovDirection.values().forEach { dir ->
                        FilterChip(
                            selected = state.fovDirection == dir,
                            onClick = { viewModel.selectFovDirection(dir) },
                            label = { Text(dir.label) }
                        )
                    }
                }
            }

            // 输入字段，根据模式切换
            when (state.mode) {
                CalcMode.FOCAL -> {
                    NumericField("工作距离 (mm)", state.workingDistance, viewModel::setWorkingDistance)
                    NumericField("视野范围 (mm)", state.fieldOfView, viewModel::setFieldOfView)
                }
                CalcMode.WORKING_DISTANCE -> {
                    NumericField("焦距 (mm)", state.focalLength, viewModel::setFocalLength)
                    NumericField("视野范围 (mm)", state.fieldOfView, viewModel::setFieldOfView)
                }
                CalcMode.FIELD_OF_VIEW -> {
                    NumericField("焦距 (mm)", state.focalLength, viewModel::setFocalLength)
                    NumericField("工作距离 (mm)", state.workingDistance, viewModel::setWorkingDistance)
                }
            }

            NumericField(
                "像素数（可选，用于计算单像素精度）",
                state.pixelCount,
                viewModel::setPixelCount,
                asInt = true
            )

            state.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = viewModel::calculate,
                modifier = Modifier.fillMaxWidth()
            ) { Text("计 算") }

            state.result?.let { result ->
                ResultCard(
                    result = result,
                    onViewMatches = {
                        onViewMatches(
                            result.focalLengthMm,
                            state.selectedSensor?.width,
                            state.selectedSensor?.height,
                            result.workingDistanceMm
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SensorDropdown(
    sensors: List<SensorSize>,
    selected: SensorSize?,
    onSelect: (SensorSize) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selected?.let { "${it.spec}  (${formatDouble(it.width)}×${formatDouble(it.height)} mm)" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("传感器靶面") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        androidx.compose.material3.ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            sensors.forEach { s ->
                DropdownMenuItem(
                    text = { Text("${s.spec}  (${formatDouble(s.width)}×${formatDouble(s.height)} mm)") },
                    onClick = { onSelect(s); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun NumericField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    asInt: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = if (asInt) KeyboardType.Number else KeyboardType.Decimal
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultCard(result: CalcResult, onViewMatches: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("计算结果", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                ResultCell("推荐焦距", result.focalLengthMm?.let { "%.2f mm".format(it) } ?: "-", Modifier.weight(1f))
                ResultCell("工作距离", result.workingDistanceMm?.let { formatDistance(it) } ?: "-", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                ResultCell("视野", result.fieldOfViewMm?.let { "%.2f mm".format(it) } ?: "-", Modifier.weight(1f))
                ResultCell("光学倍率", "%.4fx".format(result.magnification), Modifier.weight(1f))
            }
            result.pixelPrecisionMm?.let {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    ResultCell("像素精度", "%.4f mm/px".format(it), Modifier.weight(1f))
                    ResultCell("所用靶面", "${result.sensorSpec} (${formatDouble(result.usedSensorMm)}mm)", Modifier.weight(1f))
                }
            }
            OutlinedButton(
                onClick = onViewMatches,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            ) { Text("查看匹配镜头 →") }
        }
    }
}

@Composable
private fun ResultCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

private fun formatDouble(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else "%.2f".format(v).trimEnd('0').trimEnd('.')

private fun formatDistance(mm: Double): String =
    if (mm >= 1000) "%.2f m".format(mm / 1000) else "%.2f mm".format(mm)
