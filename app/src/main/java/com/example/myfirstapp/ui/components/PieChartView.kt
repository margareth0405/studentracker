package com.example.myfirstapp.ui.components

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate

@Composable
fun PieChartView(
    onTime: Int,
    late: Int,
    modifier: Modifier = Modifier
) {

    AndroidView(
        modifier = modifier,
        factory = { context ->
            PieChart(context).apply {

                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                description.isEnabled = false
                setUsePercentValues(true)
                setEntryLabelTextSize(14f)
                centerText = "Pass Status"
                setCenterTextSize(16f)
            }
        },
        update = { chart ->

            val entries = listOf(
                PieEntry(onTime.toFloat(), "On Time"),
                PieEntry(late.toFloat(), "Late")
            )

            val dataSet = PieDataSet(entries, "").apply {
                colors = ColorTemplate.MATERIAL_COLORS.toList()
                valueTextSize = 14f
            }

            chart.data = PieData(dataSet)
            chart.invalidate()
        }
    )
}