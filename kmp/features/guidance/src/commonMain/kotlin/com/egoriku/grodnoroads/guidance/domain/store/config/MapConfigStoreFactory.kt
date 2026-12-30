package com.egoriku.grodnoroads.guidance.domain.store.config

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import com.egoriku.grodnoroads.guidance.domain.model.AppMode
import com.egoriku.grodnoroads.guidance.domain.model.DynamicZoomCalculator
import com.egoriku.grodnoroads.guidance.domain.model.DynamicZoomCalculatorImpl
import com.egoriku.grodnoroads.guidance.domain.model.MapInternalConfig
import com.egoriku.grodnoroads.guidance.domain.model.area.Area
import com.egoriku.grodnoroads.guidance.domain.repository.CityAreasRepository
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent.CheckLocation
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent.ChooseLocation
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent.StartDriveMode
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent.StopDriveMode
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.StoreState
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStoreFactory.Message.ChangeAppMode
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStoreFactory.Message.LongPressReporting
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStoreFactory.Message.OnAlertRadius
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStoreFactory.Message.OnAreasParsed
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStoreFactory.Message.OnMapConfigInternal
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStoreFactory.Message.OnUserZoomLevel
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStoreFactory.Message.OnZoomLevel
import com.egoriku.grodnoroads.location.util.PolyUtil
import com.egoriku.grodnoroads.shared.persistent.alert.alertsDistanceInCity
import com.egoriku.grodnoroads.shared.persistent.alert.alertsDistanceOutsideCity
import com.egoriku.grodnoroads.shared.persistent.alert.alertsEnabled
import com.egoriku.grodnoroads.shared.persistent.alert.alertsVoiceAlertEnabled
import com.egoriku.grodnoroads.shared.persistent.alert.alertsVolumeLevel
import com.egoriku.grodnoroads.shared.persistent.alert.isNotifyCarCrash
import com.egoriku.grodnoroads.shared.persistent.alert.isNotifyMediumSpeedCameras
import com.egoriku.grodnoroads.shared.persistent.alert.isNotifyMobileCameras
import com.egoriku.grodnoroads.shared.persistent.alert.isNotifyRoadIncidents
import com.egoriku.grodnoroads.shared.persistent.alert.isNotifyStationaryCameras
import com.egoriku.grodnoroads.shared.persistent.alert.isNotifyTrafficJam
import com.egoriku.grodnoroads.shared.persistent.alert.isNotifyTrafficPolice
import com.egoriku.grodnoroads.shared.persistent.alert.isNotifyWildAnimals
import com.egoriku.grodnoroads.shared.persistent.appearance.keepScreenOn
import com.egoriku.grodnoroads.shared.persistent.debug.showMapDebugOverlay
import com.egoriku.grodnoroads.shared.persistent.map.drivemode.dynamicZoomEnabled
import com.egoriku.grodnoroads.shared.persistent.map.drivemode.mapZoomInCity
import com.egoriku.grodnoroads.shared.persistent.map.drivemode.mapZoomOutCity
import com.egoriku.grodnoroads.shared.persistent.map.location.defaultCity
import com.egoriku.grodnoroads.shared.persistent.map.mapinfo.isShowCarCrash
import com.egoriku.grodnoroads.shared.persistent.map.mapinfo.isShowMediumSpeedCameras
import com.egoriku.grodnoroads.shared.persistent.map.mapinfo.isShowMobileCameras
import com.egoriku.grodnoroads.shared.persistent.map.mapinfo.isShowRoadIncidents
import com.egoriku.grodnoroads.shared.persistent.map.mapinfo.isShowStationaryCameras
import com.egoriku.grodnoroads.shared.persistent.map.mapinfo.isShowTrafficJam
import com.egoriku.grodnoroads.shared.persistent.map.mapinfo.isShowTrafficPolice
import com.egoriku.grodnoroads.shared.persistent.map.mapinfo.isShowWildAnimals
import com.egoriku.grodnoroads.shared.persistent.map.mapstyle.mapType
import com.egoriku.grodnoroads.shared.persistent.map.mapstyle.trafficJamOnMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class MapConfigStoreFactory(
    private val storeFactory: StoreFactory,
    private val dataStore: DataStore<Preferences>,
    private val cityAreasRepository: CityAreasRepository,
    private val dynamicZoomCalculator: DynamicZoomCalculator = DynamicZoomCalculatorImpl()
) {
    private sealed interface Message {
        data class OnMapConfigInternal(
            val mapConfig: MapInternalConfig
        ) : Message

        data class OnZoomLevel(
            val zoomLevel: Float
        ) : Message

        data class OnAlertRadius(
            val radius: Int
        ) : Message

        data class OnUserZoomLevel(
            val userZoomLevel: Float
        ) : Message

        data class ChangeAppMode(
            val appMode: AppMode,
            val isChooseInDriveMode: Boolean = false,
            val longPressReportingInDriveMode: Boolean = false
        ) : Message

        data class LongPressReporting(
            val longPressReportingInDriveMode: Boolean
        ) : Message

        data class OnAreasParsed(
            val areas: List<Area>
        ) : Message
    }

    fun create(): MapConfigStore =
        object :
            MapConfigStore,
            Store<Intent, StoreState, Nothing> by storeFactory.create(
                initialState = StoreState(),
                executorFactory =
                    coroutineExecutorFactory(Dispatchers.Main) {
                        onAction<Unit> {
                            dataStore.data
                                .map { pref ->
                                    MapInternalConfig(
                                        zoomLevelInCity = pref.mapZoomInCity,
                                        zoomLevelOutOfCity = pref.mapZoomOutCity,
                                        dynamicZoomEnabled = pref.dynamicZoomEnabled,
                                        alertsDistanceInCity = pref.alertsDistanceInCity,
                                        alertsDistanceOutCity = pref.alertsDistanceOutsideCity,
                                        mapInfo =
                                            MapInternalConfig.MapInfo(
                                                showStationaryCameras = pref.isShowStationaryCameras,
                                                showMediumSpeedCameras = pref.isShowMediumSpeedCameras,
                                                showMobileCameras = pref.isShowMobileCameras,
                                                showRoadIncident = pref.isShowRoadIncidents,
                                                showTrafficPolice = pref.isShowTrafficPolice,
                                                showTrafficJam = pref.isShowTrafficJam,
                                                showCarCrash = pref.isShowCarCrash,
                                                showWildAnimals = pref.isShowWildAnimals
                                            ),
                                        alertsInfo =
                                            MapInternalConfig.AlertsInfo(
                                                alertsEnabled = pref.alertsEnabled,
                                                alertsVolumeLevel = pref.alertsVolumeLevel,
                                                voiceAlertsEnabled = pref.alertsVoiceAlertEnabled,
                                                notifyStationaryCameras = pref.isNotifyStationaryCameras,
                                                notifyMediumSpeedCameras = pref.isNotifyMediumSpeedCameras,
                                                notifyMobileCameras = pref.isNotifyMobileCameras,
                                                notifyRoadIncident = pref.isNotifyRoadIncidents,
                                                notifyTrafficPolice = pref.isNotifyTrafficPolice,
                                                notifyTrafficJam = pref.isNotifyTrafficJam,
                                                notifyCarCrash = pref.isNotifyCarCrash,
                                                notifyWildAnimals = pref.isNotifyWildAnimals
                                            ),
                                        trafficJanOnMap = pref.trafficJamOnMap,
                                        mapType = pref.mapType,
                                        keepScreenOn = pref.keepScreenOn,
                                        showMapDebugOverlay = pref.showMapDebugOverlay
                                    )
                                }.distinctUntilChanged()
                                .onEach { dispatch(OnMapConfigInternal(it)) }
                                .launchIn(this)

                            dataStore.data
                                .map { it.defaultCity }
                                .distinctUntilChanged()
                                .onEach { city -> dispatch(OnZoomLevel(city.defaultZoom)) }
                                .launchIn(this)

                            launch {
                                dispatch(OnAreasParsed(cityAreasRepository.load()))
                            }
                        }
                        onIntent<CheckLocation> { location ->
                            val areas = state().areas
                            val latLng = location.latLng

                            if (areas.isEmpty()) return@onIntent
                            val isCityArea =
                                areas.any {
                                    PolyUtil.containsLocation(latLng, it.coordinates, false)
                                }

                            val internalConfig = state().mapInternalConfig
                            val zoomLevel =
                                when {
                                    internalConfig.dynamicZoomEnabled && state().currentAppMode == AppMode.Drive -> {
                                        dynamicZoomCalculator.calculateZoomLevel(speedKmh = location.speed)
                                    }
                                    isCityArea -> {
                                        internalConfig.zoomLevelInCity
                                    }
                                    else -> {
                                        internalConfig.zoomLevelOutOfCity
                                    }
                                }
                            dispatch(OnZoomLevel(zoomLevel))

                            val alertRadius =
                                when {
                                    isCityArea -> internalConfig.alertsDistanceInCity
                                    else -> internalConfig.alertsDistanceOutCity
                                }
                            dispatch(OnAlertRadius(radius = alertRadius))
                        }
                        onIntent<StartDriveMode> {
                            dispatch(ChangeAppMode(appMode = AppMode.Drive))
                            dispatch(OnZoomLevel(zoomLevel = state().mapInternalConfig.zoomLevelInCity))
                        }
                        onIntent<StopDriveMode> {
                            dispatch(ChangeAppMode(appMode = AppMode.Default))
                            dispatch(OnZoomLevel(zoomLevel = state().userZoomLevel))
                        }
                        onIntent<ChooseLocation.OpenChooseLocation> {
                            val state = state()

                            when (state.currentAppMode) {
                                AppMode.Default -> {
                                    dispatch(
                                        ChangeAppMode(
                                            appMode = AppMode.ChooseLocation,
                                            isChooseInDriveMode = false
                                        )
                                    )
                                    if (state.userZoomLevel < state.mapInternalConfig.zoomLevelInCity) {
                                        dispatch(OnZoomLevel(zoomLevel = state.mapInternalConfig.zoomLevelInCity))
                                    } else {
                                        dispatch(OnZoomLevel(zoomLevel = state.userZoomLevel))
                                    }
                                }
                                AppMode.Drive -> {
                                    dispatch(
                                        ChangeAppMode(
                                            appMode = AppMode.ChooseLocation,
                                            isChooseInDriveMode = true
                                        )
                                    )
                                    dispatch(OnZoomLevel(zoomLevel = state.userZoomLevel))
                                }
                                else -> {}
                            }
                        }
                        onIntent<ChooseLocation.LongPressReporting> {
                            when (state().currentAppMode) {
                                AppMode.Default -> {
                                    dispatch(LongPressReporting(longPressReportingInDriveMode = false))
                                }
                                AppMode.Drive -> {
                                    dispatch(LongPressReporting(longPressReportingInDriveMode = true))
                                }
                                else -> {}
                            }
                        }
                        onIntent<ChooseLocation.CancelChooseLocation> {
                            if (state().isChooseInDriveMode || state().longPressReportingInDriveMode) {
                                dispatch(ChangeAppMode(appMode = AppMode.Drive))
                            } else {
                                dispatch(ChangeAppMode(appMode = AppMode.Default))
                                dispatch(OnZoomLevel(zoomLevel = state().userZoomLevel))
                            }
                        }
                        onIntent<ChooseLocation.UserMapZoom> {
                            if (state().userZoomLevel != it.zoom) {
                                dispatch(OnUserZoomLevel(it.zoom))
                            }
                        }
                    },
                bootstrapper = SimpleBootstrapper(Unit),
                reducer = { message: Message ->
                    when (message) {
                        is OnMapConfigInternal -> {
                            copy(mapInternalConfig = message.mapConfig)
                        }
                        is OnZoomLevel -> {
                            copy(zoomLevel = message.zoomLevel)
                        }
                        is ChangeAppMode -> {
                            copy(
                                currentAppMode = message.appMode,
                                isChooseInDriveMode = message.isChooseInDriveMode,
                                longPressReportingInDriveMode = message.longPressReportingInDriveMode
                            )
                        }
                        is OnUserZoomLevel -> {
                            copy(userZoomLevel = message.userZoomLevel)
                        }
                        is OnAlertRadius -> {
                            copy(alertRadius = message.radius)
                        }
                        is OnAreasParsed -> {
                            copy(areas = message.areas)
                        }
                        is LongPressReporting -> {
                            copy(longPressReportingInDriveMode = message.longPressReportingInDriveMode)
                        }
                    }
                }
            ) {}
}
