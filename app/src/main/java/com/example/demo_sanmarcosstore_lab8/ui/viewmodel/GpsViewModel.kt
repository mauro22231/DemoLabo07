package com.example.demo_sanmarcosstore_lab8.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_sanmarcosstore_lab8.data.local.entity.GpsGoogleEntity
import com.example.demo_sanmarcosstore_lab8.data.local.entity.GpsSensorsEntity
import com.example.demo_sanmarcosstore_lab8.data.repository.GpsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class ComparativeGpsRecord(
    val timestamp: Long,
    val google: GpsGoogleEntity?,
    val sensors: GpsSensorsEntity?
)

class GpsViewModel(
    private val gpsRepository: GpsRepository
) : ViewModel() {

    val googlePoints = gpsRepository.googlePoints.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val sensorsPoints = gpsRepository.sensorsPoints.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val comparativeHistory = combine(
        gpsRepository.googlePoints,
        gpsRepository.sensorsPoints
    ) { googleList, sensorsList ->

        val allTimestamps = (
                googleList.map { it.timestamp } +
                        sensorsList.map { it.timestamp }
                )
            .distinct()
            .sortedDescending()

        allTimestamps.map { timestamp ->
            ComparativeGpsRecord(
                timestamp = timestamp,
                google = googleList.find {
                    it.timestamp == timestamp
                },
                sensors = sensorsList.find {
                    it.timestamp == timestamp
                }
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )
}