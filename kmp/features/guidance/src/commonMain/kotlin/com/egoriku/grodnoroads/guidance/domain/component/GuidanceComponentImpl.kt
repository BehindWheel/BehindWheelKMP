package com.egoriku.grodnoroads.guidance.domain.component

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.arkivanov.mvikotlin.core.binder.BinderLifecycleMode
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.bind
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.states
import com.egoriku.grodnoroads.eventreporting.domain.component.EventReportingComponent
import com.egoriku.grodnoroads.eventreporting.domain.component.buildEventReportingComponent
import com.egoriku.grodnoroads.eventreporting.domain.store.Label.GeneralError
import com.egoriku.grodnoroads.eventreporting.domain.store.Label.ReportingDisabled
import com.egoriku.grodnoroads.eventreporting.domain.store.Label.ReportingSuccess
import com.egoriku.grodnoroads.eventreporting.domain.store.Label.ReportingTooOften
import com.egoriku.grodnoroads.guidance.domain.model.Alert
import com.egoriku.grodnoroads.guidance.domain.model.AppMode
import com.egoriku.grodnoroads.guidance.domain.model.LastLocation
import com.egoriku.grodnoroads.guidance.domain.model.MapBottomSheet
import com.egoriku.grodnoroads.guidance.domain.model.MapConfig
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent
import com.egoriku.grodnoroads.guidance.domain.model.MapEvents
import com.egoriku.grodnoroads.guidance.domain.model.event.AlertEvent
import com.egoriku.grodnoroads.guidance.domain.model.event.Notification
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent.CheckLocation
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent.ChooseLocation
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent.StartDriveMode
import com.egoriku.grodnoroads.guidance.domain.store.config.MapConfigStore.Intent.StopDriveMode
import com.egoriku.grodnoroads.guidance.domain.store.dialog.DialogStore
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Label
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore
import com.egoriku.grodnoroads.guidance.domain.util.OverSpeedAlert
import com.egoriku.grodnoroads.guidance.domain.util.alertMessagesTransformation
import com.egoriku.grodnoroads.guidance.domain.util.alertSoundTransformation
import com.egoriku.grodnoroads.guidance.domain.util.filterMapEvents
import com.egoriku.grodnoroads.guidance.domain.util.overSpeedTransformation
import com.egoriku.grodnoroads.location.LatLng
import com.egoriku.grodnoroads.quicksettings.domain.component.QuickSettingsComponent
import com.egoriku.grodnoroads.quicksettings.domain.component.buildQuickSettingsComponent
import com.egoriku.grodnoroads.shared.models.reporting.ReportParams
import com.egoriku.grodnoroads.specialevent.domain.component.specialevent.SpecialEventComponent
import com.egoriku.grodnoroads.specialevent.domain.component.specialevent.buildSpecialEventComponent
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

fun buildGuidanceComponent(
    componentContext: ComponentContext,
    onOpenReporting: () -> Unit
): GuidanceComponent = GuidanceComponentImpl(componentContext, onOpenReporting)

@OptIn(FlowPreview::class)
internal class GuidanceComponentImpl(
    componentContext: ComponentContext,
    private val onOpenReporting: () -> Unit
) : GuidanceComponent,
    ComponentContext by componentContext,
    KoinComponent {
    private val eventReportingComponent: EventReportingComponent =
        buildEventReportingComponent(childContext("event_reporting"))

    override val quickSettingsComponent: QuickSettingsComponent =
        buildQuickSettingsComponent(childContext("quick_settings"))

    override val specialEventComponent: SpecialEventComponent =
        buildSpecialEventComponent(childContext(key = "special_event"))

    private val dialogStore: DialogStore = instanceKeeper.getStore(::get)
    private val locationStore: LocationStore = instanceKeeper.getStore(::get)
    private val mapConfigStore: MapConfigStore = instanceKeeper.getStore(::get)
    private val mapEventsStore: MapEventsStore = instanceKeeper.getStore(::get)

    private val stationary = mapEventsStore.states.map { it.stationaryCameras }
    private val mediumSpeed = mapEventsStore.states.map { it.mediumSpeedCameras }
    private val mobile = mapEventsStore.states.map { it.mobileCameras }
    private val reports = mapEventsStore.states.map { it.reports }

    private val mapInfo = mapConfigStore.states.map { it.mapInternalConfig.mapInfo }
    private val alertInfo = mapConfigStore.states.map { it.mapInternalConfig.alertsInfo }

    private val coroutineScope = coroutineScope(Dispatchers.Main)

    private val backCallback =
        BackCallback {
            when (mapConfigStore.state.currentAppMode) {
                AppMode.Drive -> {
                    stopDriveMode()
                }
                AppMode.ChooseLocation -> {
                    cancelChooseLocationFlow()
                }
                else -> {}
            }
        }

    init {
        backHandler.register(backCallback)

        mapConfigStore.states
            .map { it.currentAppMode }
            .onEach { backCallback.isEnabled = it != AppMode.Default }
            .launchIn(coroutineScope)

        bind(lifecycle, BinderLifecycleMode.CREATE_DESTROY) {
            locationStore.labels bindTo ::bindLocationLabel
        }

        eventReportingComponent.labels
            .onEach { label ->
                when (label) {
                    GeneralError -> notificationEvents.tryEmit(Notification.GeneralError)
                    ReportingDisabled -> notificationEvents.tryEmit(Notification.ReportingDisabled)
                    ReportingTooOften -> notificationEvents.tryEmit(Notification.ReportingTooOften)
                    ReportingSuccess -> notificationEvents.tryEmit(Notification.RepostingSuccess)
                }
            }.launchIn(coroutineScope)

        combine(
            flow = alerts,
            flow2 = alertInfo,
            flow3 = appMode,
            transform = alertSoundTransformation()
        ).distinctUntilChanged()
            .debounce(500.milliseconds)
            .onEach { data ->
                data.onEach { alert ->
                    when (alert) {
                        is Alert.CameraAlert -> {
                            alertEvents.tryEmit(
                                AlertEvent.CameraLimit(
                                    id = alert.id,
                                    speedLimit = alert.speedLimit,
                                    cameraType = alert.cameraType
                                )
                            )
                        }
                        is Alert.IncidentAlert -> {
                            alertEvents.tryEmit(
                                AlertEvent.IncidentAlert(
                                    id = alert.id,
                                    mapEventType = alert.mapEventType
                                )
                            )
                        }
                    }
                }
            }.launchIn(coroutineScope)

        combine(
            flow = overSpeed,
            flow2 = alertInfo.map { it.voiceAlertsEnabled },
            transform = ::Pair
        ).distinctUntilChanged()
            .debounce(500.milliseconds)
            .onEach { (overSpeed, voiceAlertsEnabled) ->
                if (voiceAlertsEnabled) {
                    when (overSpeed) {
                        is OverSpeedAlert.None -> {}
                        is OverSpeedAlert.Regular -> {
                            alertEvents.tryEmit(AlertEvent.OverSpeed)
                        }
                        is OverSpeedAlert.Double -> {
                            alertEvents.tryEmit(AlertEvent.OverSpeedDouble(id = overSpeed.cameraId))
                        }
                    }
                }
            }.launchIn(coroutineScope)

        alertInfo
            .distinctUntilChanged()
            .onEach {
                alertEvents.tryEmit(
                    AlertEvent.VolumeChange(
                        volume = it.alertsVolumeLevel.volumeLevel,
                        loudness = it.alertsVolumeLevel.loudness.value
                    )
                )
            }.launchIn(coroutineScope)
    }

    override val notificationEvents: MutableSharedFlow<Notification> =
        MutableSharedFlow(extraBufferCapacity = 1)

    override val alertEvents: MutableSharedFlow<AlertEvent> =
        MutableSharedFlow(extraBufferCapacity = 1)

    override val appMode: Flow<AppMode>
        get() = mapConfigStore.states.map { it.currentAppMode }

    override val mapBottomSheet: Flow<MapBottomSheet>
        get() = dialogStore.states.map { it.mapBottomSheet }

    override val userCount: Flow<Int>
        get() = mapEventsStore.states.map { it.userCount }

    override val longPressReportingInDriveMode: Flow<Boolean>
        get() = mapConfigStore.states.map { it.longPressReportingInDriveMode }

    override val mapConfig: Flow<MapConfig>
        get() =
            mapConfigStore.states.map {
                MapConfig(
                    zoomLevel = it.zoomLevel,
                    trafficJanOnMap = it.mapInternalConfig.trafficJanOnMap,
                    mapType = it.mapInternalConfig.mapType,
                    keepScreenOn = it.mapInternalConfig.keepScreenOn,
                    alertRadius = it.alertRadius,
                    alertsEnabled = it.mapInternalConfig.alertsInfo.alertsEnabled,
                    isChooseInDriveMode = it.isChooseInDriveMode,
                    showMapDebugOverlay = it.mapInternalConfig.showMapDebugOverlay
                )
            }

    override val mapEvents: Flow<MapEvents>
        get() =
            combine(
                flow = reports,
                flow2 = stationary,
                flow3 = mobile,
                flow4 = mediumSpeed,
                flow5 = mapInfo,
                transform = filterMapEvents()
            ).flowOn(Dispatchers.Default)

    override val lastLocation: Flow<LastLocation>
        get() = locationStore.states.map { it.lastLocation }

    override val initialLocation: Flow<LatLng>
        get() = locationStore.states.map { it.initialLocation }

    override val alerts: Flow<List<Alert>>
        get() =
            combine(
                flow = mapEvents,
                flow2 = lastLocation,
                flow3 = mapConfig,
                flow4 = appMode,
                transform = alertMessagesTransformation()
            ).flowOn(Dispatchers.Default)

    private val overSpeed: Flow<OverSpeedAlert>
        get() =
            combine(
                flow = alerts,
                flow2 = lastLocation,
                transform = overSpeedTransformation()
            ).flowOn(Dispatchers.Default)

    override val speedLimit: Flow<Int>
        get() =
            overSpeed.map {
                when (it) {
                    OverSpeedAlert.None -> -1
                    is OverSpeedAlert.Regular -> it.speedLimit
                    is OverSpeedAlert.Double -> it.speedLimit
                }
            }

    override fun startDriveMode() {
        locationStore.accept(LocationStore.Intent.StartLocationUpdates)
        mapConfigStore.accept(StartDriveMode)
    }

    override fun stopDriveMode() {
        locationStore.accept(LocationStore.Intent.StopLocationUpdates)
        mapConfigStore.accept(StopDriveMode)
    }

    override fun requestCurrentLocation() {
        locationStore.accept(LocationStore.Intent.RequestCurrentLocation)
    }

    override fun setLocation(latLng: LatLng) {
        locationStore.accept(LocationStore.Intent.SetUserLocation(latLng))
    }

    override fun processReporting(params: ReportParams) {
        eventReportingComponent.report(
            params = params,
            latLng = locationStore.state.userLocation.latLng
        )

        if (!mapConfigStore.state.isChooseInDriveMode) {
            locationStore.accept(LocationStore.Intent.InvalidateLocation)
        }
        mapConfigStore.accept(ChooseLocation.CancelChooseLocation)
    }

    override fun cancelReporting() {
        if (mapConfigStore.state.longPressReportingInDriveMode) {
            mapConfigStore.accept(ChooseLocation.CancelChooseLocation)
        }
    }

    override fun switchToChooseLocationFlow() {
        mapConfigStore.accept(ChooseLocation.OpenChooseLocation)
    }

    override fun cancelChooseLocationFlow() {
        if (!mapConfigStore.state.isChooseInDriveMode) {
            locationStore.accept(LocationStore.Intent.InvalidateLocation)
        }
        mapConfigStore.accept(ChooseLocation.CancelChooseLocation)
    }

    override fun startReporting(latLng: LatLng) {
        onOpenReporting()
        setLocation(latLng)
    }

    override fun longPressReporting(latLng: LatLng) {
        mapConfigStore.accept(ChooseLocation.LongPressReporting)
        startReporting(latLng)
    }

    override fun setUserMapZoom(zoom: Float) {
        mapConfigStore.accept(ChooseLocation.UserMapZoom(zoom))
    }

    override fun showMarkerInfoDialog(reports: MapEvent.Reports) {
        dialogStore.accept(DialogStore.Intent.OpenMarkerInfoDialog(reports = reports))
    }

    override fun confirmReport(reports: MapEvent.Reports) {
        eventReportingComponent.report(
            params =
                ReportParams.EventReport(
                    mapEventType = reports.mapEventType,
                    shortMessage = reports.shortMessage,
                    message = "${reports.shortMessage} - актуально"
                ),
            latLng = reports.position
        )
    }

    override fun openQuickSettings() {
        dialogStore.accept(DialogStore.Intent.OpenQuickSettings)
    }

    override fun closeDialog() = dialogStore.accept(DialogStore.Intent.CloseDialog)

    private fun bindLocationLabel(label: Label) =
        when (label) {
            is Label.NewLocation -> mapConfigStore.accept(CheckLocation(label.latLng, label.speed))
        }
}
