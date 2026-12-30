package com.egoriku.grodnoroads.guidance.domain.model

import com.egoriku.grodnoroads.shared.persistent.alert.VolumeLevel
import com.egoriku.grodnoroads.shared.persistent.map.mapstyle.MapType

internal data class MapInternalConfig(
    val zoomLevelInCity: Float,
    val zoomLevelOutOfCity: Float,
    val dynamicZoomEnabled: Boolean,
    val alertsDistanceInCity: Int,
    val alertsDistanceOutCity: Int,
    val mapInfo: MapInfo,
    val alertsInfo: AlertsInfo,
    val trafficJanOnMap: Boolean,
    val mapType: MapType,
    val keepScreenOn: Boolean,
    val showMapDebugOverlay: Boolean
) {
    internal data class MapInfo(
        val showStationaryCameras: Boolean,
        val showMediumSpeedCameras: Boolean,
        val showMobileCameras: Boolean,
        val showRoadIncident: Boolean,
        val showTrafficPolice: Boolean,
        val showCarCrash: Boolean,
        val showTrafficJam: Boolean,
        val showWildAnimals: Boolean
    )

    internal data class AlertsInfo(
        val alertsEnabled: Boolean,
        val alertsVolumeLevel: VolumeLevel,
        val voiceAlertsEnabled: Boolean,
        val notifyStationaryCameras: Boolean,
        val notifyMediumSpeedCameras: Boolean,
        val notifyMobileCameras: Boolean,
        val notifyRoadIncident: Boolean,
        val notifyTrafficPolice: Boolean,
        val notifyCarCrash: Boolean,
        val notifyTrafficJam: Boolean,
        val notifyWildAnimals: Boolean
    )

    companion object {
        val EMPTY =
            MapInternalConfig(
                zoomLevelInCity = -1f,
                zoomLevelOutOfCity = -1f,
                dynamicZoomEnabled = false,
                alertsDistanceInCity = -1,
                alertsDistanceOutCity = -1,
                mapInfo =
                    MapInfo(
                        showStationaryCameras = false,
                        showMediumSpeedCameras = false,
                        showMobileCameras = false,
                        showRoadIncident = false,
                        showTrafficPolice = false,
                        showCarCrash = false,
                        showTrafficJam = false,
                        showWildAnimals = false
                    ),
                alertsInfo =
                    AlertsInfo(
                        alertsEnabled = false,
                        alertsVolumeLevel = VolumeLevel.Default,
                        voiceAlertsEnabled = false,
                        notifyStationaryCameras = false,
                        notifyMediumSpeedCameras = false,
                        notifyMobileCameras = false,
                        notifyRoadIncident = false,
                        notifyTrafficPolice = false,
                        notifyCarCrash = false,
                        notifyTrafficJam = false,
                        notifyWildAnimals = false
                    ),
                trafficJanOnMap = false,
                mapType = MapType.Normal,
                keepScreenOn = false,
                showMapDebugOverlay = false
            )
    }
}
