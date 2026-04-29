package com.mindvision.lensapp.ui.reference

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindvision.lensapp.domain.model.SensorSize
import com.mindvision.lensapp.domain.repository.LensRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

@HiltViewModel
class ReferenceViewModel @Inject constructor(
    repository: LensRepository
) : ViewModel() {
    val sensors = repository.getAllSensors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferenceScreen(viewModel: ReferenceViewModel = hiltViewModel()) {
    val sensors by viewModel.sensors.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("参考资料") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.padding(inner).fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp)
        ) {
            item {
                Text(
                    "传感器靶面尺寸参考",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            item { SensorSizeTable(sensors) }

            item {
                Text(
                    "光学公式速查",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            item { FormulaCard() }

            item {
                Text(
                    "接口类型",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            item { MountReferenceCard() }
        }
    }
}

@Composable
private fun SensorSizeTable(sensors: List<SensorSize>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            HeaderRow()
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            sensors.forEach { s ->
                SensorRow(s)
            }
        }
    }
}

@Composable
private fun HeaderRow() {
    Row(Modifier.fillMaxWidth()) {
        HeaderCell("规格", 1.2f)
        HeaderCell("宽(mm)", 1f)
        HeaderCell("高(mm)", 1f)
        HeaderCell("对角线", 1f)
        HeaderCell("宽高比", 1f)
    }
}

@Composable
private fun SensorRow(s: SensorSize) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Cell(s.spec, 1.2f, bold = true)
        Cell("%.2f".format(s.width), 1f)
        Cell("%.2f".format(s.height), 1f)
        Cell("%.2f".format(s.diagonal), 1f)
        Cell(s.aspectRatio, 1f)
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.HeaderCell(text: String, weight: Float) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.weight(weight)
    )
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Cell(text: String, weight: Float, bold: Boolean = false) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (bold) FontWeight.Medium else FontWeight.Normal,
        modifier = Modifier.weight(weight)
    )
}

@Composable
private fun FormulaCard() {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FormulaLine("f  = WD × S / FOV", "求焦距")
            FormulaLine("WD = f × FOV / S", "求工作距离")
            FormulaLine("FOV = WD × S / f", "求视野")
            FormulaLine("M  = S / FOV",     "求光学倍率")
            HorizontalDivider(Modifier.padding(vertical = 6.dp))
            Text("f: 焦距(mm)   WD: 工作距离(mm)", style = MaterialTheme.typography.bodySmall)
            Text("S: 靶面宽/高(mm)   FOV: 视野(mm)", style = MaterialTheme.typography.bodySmall)
            Text("M: 光学放大倍率 = 传感器尺寸/视野", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun FormulaLine(formula: String, desc: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            formula,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1.5f)
        )
        Text(
            desc,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MountReferenceCard() {
    val rows = listOf(
        Triple("C-Mount",   "17.526mm", "FA镜头全系列"),
        Triple("CS-Mount",  "12.5mm",   "部分小靶面镜头"),
        Triple("F-Mount",   "46.5mm",   "大靶面/线扫"),
        Triple("M58×0.75",  "12mm",     "线扫8K系列"),
        Triple("M42×1",     "45.5mm",   "部分大靶面"),
        Triple("V-Mount",   "可变",     "线扫镜头")
    )
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth()) {
                HeaderCell("接口", 1f)
                HeaderCell("法兰距", 1f)
                HeaderCell("常见系列", 1.5f)
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            rows.forEach { (m, fd, series) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Cell(m, 1f, bold = true)
                    Cell(fd, 1f)
                    Cell(series, 1.5f)
                }
            }
        }
    }
}
