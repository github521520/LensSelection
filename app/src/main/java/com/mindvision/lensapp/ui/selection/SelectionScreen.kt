package com.mindvision.lensapp.ui.selection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindvision.lensapp.ui.components.LensCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SelectionScreen(
    onLensClick: (Long) -> Unit,
    viewModel: SelectionViewModel = hiltViewModel()
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val products by viewModel.results.collectAsStateWithLifecycle()
    val ranked = viewModel.rank(products)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("镜头选型")
                        state.targetFocalLength?.let {
                            Text(
                                "智能推荐 · 目标焦距 %.1fmm".format(it),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::clearFilters) { Text("重置", color = MaterialTheme.colorScheme.onPrimary) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.padding(inner).fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    placeholder = { Text("搜索型号或系列...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                FilterSection("镜头系列") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.allSeries.forEach { s ->
                            FilterChip(
                                selected = s in state.selectedSeries,
                                onClick = { viewModel.toggleSeries(s) },
                                label = { Text(s) }
                            )
                        }
                    }
                }
            }

            item {
                FilterSection("焦距范围 (${state.focalMin.toInt()} ~ ${state.focalMax.toInt()} mm)") {
                    RangeSlider(
                        value = state.focalMin..state.focalMax,
                        onValueChange = { viewModel.setFocalRange(it.start, it.endInclusive) },
                        valueRange = state.focalRangeMin..state.focalRangeMax,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                FilterSection("靶面尺寸") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.allSensors.forEach { s ->
                            FilterChip(
                                selected = s in state.selectedSensors,
                                onClick = { viewModel.toggleSensor(s) },
                                label = { Text(s) }
                            )
                        }
                    }
                }
            }

            item {
                FilterSection("接口类型") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.allMounts.forEach { m ->
                            FilterChip(
                                selected = m in state.selectedMounts,
                                onClick = { viewModel.toggleMount(m) },
                                label = { Text(m) }
                            )
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Text(
                        "匹配结果 (${ranked.size} 款)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            items(items = ranked, key = { it.first.id }) { (lens, score) ->
                LensCard(
                    lens = lens,
                    matchScore = score,
                    onClick = { onLensClick(lens.id) }
                )
            }

            if (ranked.isEmpty()) {
                item {
                    Column(Modifier.fillMaxWidth().padding(32.dp)) {
                        Text(
                            "没有匹配的镜头。请调整筛选条件。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSection(title: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(vertical = 2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Row(Modifier.padding(top = 6.dp).fillMaxWidth()) { content() }
    }
}

