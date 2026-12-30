@file:Suppress("NAME_SHADOWING")

package com.egoriku.grodnoroads.guidance.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.unit.dp
import com.egoriku.grodnoroads.compose.resources.Res
import com.egoriku.grodnoroads.compose.resources.reporting_notification_disabled
import com.egoriku.grodnoroads.compose.resources.reporting_notification_error
import com.egoriku.grodnoroads.compose.resources.reporting_notification_sent
import com.egoriku.grodnoroads.compose.resources.reporting_notification_too_often
import com.egoriku.grodnoroads.compose.resources.snackbar_in_app_update_install
import com.egoriku.grodnoroads.compose.snackbar.SnackbarHost
import com.egoriku.grodnoroads.compose.snackbar.model.MessageData.StringRes
import com.egoriku.grodnoroads.compose.snackbar.model.SnackbarMessage.ActionMessage
import com.egoriku.grodnoroads.compose.snackbar.model.SnackbarMessage.SimpleMessage
import com.egoriku.grodnoroads.compose.snackbar.model.SnackbarState
import com.egoriku.grodnoroads.extensions.coroutines.reLaunch
import com.egoriku.grodnoroads.extensions.decompose.onChild
import com.egoriku.grodnoroads.foundation.core.alignment.OffsetAlignment
import com.egoriku.grodnoroads.foundation.core.animation.FadeInOutAnimatedVisibility
import com.egoriku.grodnoroads.foundation.core.rememberMutableFloatState
import com.egoriku.grodnoroads.foundation.core.rememberMutableState
import com.egoriku.grodnoroads.foundation.core.thenIf
import com.egoriku.grodnoroads.foundation.icons.GrodnoRoads
import com.egoriku.grodnoroads.foundation.icons.outlined.CheckCircle
import com.egoriku.grodnoroads.foundation.icons.outlined.Error
import com.egoriku.grodnoroads.guidance.domain.component.GuidanceComponent
import com.egoriku.grodnoroads.guidance.domain.model.AppMode
import com.egoriku.grodnoroads.guidance.domain.model.LastLocation
import com.egoriku.grodnoroads.guidance.domain.model.LastLocation.Companion.UNKNOWN_LOCATION
import com.egoriku.grodnoroads.guidance.domain.model.MapBottomSheet
import com.egoriku.grodnoroads.guidance.domain.model.MapConfig
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent.Camera.MediumSpeedCamera
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent.Camera.MobileCamera
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent.Camera.StationaryCamera
import com.egoriku.grodnoroads.guidance.domain.model.MapEvents
import com.egoriku.grodnoroads.guidance.domain.model.event.AlertEvent
import com.egoriku.grodnoroads.guidance.domain.model.event.Notification
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.CarCrash
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.MediumSpeed
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.MediumSpeedSmall
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.Mobile
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.MobileSmall
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.NavigationArrow
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.Police
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.RoadIncident
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.Stationary
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.StationarySmall
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.TrafficJam
import com.egoriku.grodnoroads.guidance.screen.cache.MarkerCache.AvailableMarkers.WildAnimals
import com.egoriku.grodnoroads.guidance.screen.sound.SoundController
import com.egoriku.grodnoroads.guidance.screen.ui.CameraInfo
import com.egoriku.grodnoroads.guidance.screen.ui.appupdate.InAppUpdateHandle
import com.egoriku.grodnoroads.guidance.screen.ui.dialog.MarkerInfoBottomSheet
import com.egoriku.grodnoroads.guidance.screen.ui.foundation.MapDebugOverlay
import com.egoriku.grodnoroads.guidance.screen.ui.foundation.ModalBottomSheet
import com.egoriku.grodnoroads.guidance.screen.ui.foundation.UsersCount
import com.egoriku.grodnoroads.guidance.screen.ui.google.MapOverlayActions
import com.egoriku.grodnoroads.guidance.screen.ui.google.MarkerSize.Circle
import com.egoriku.grodnoroads.guidance.screen.ui.google.MarkerSize.Large
import com.egoriku.grodnoroads.guidance.screen.ui.google.MarkerSize.Small
import com.egoriku.grodnoroads.guidance.screen.ui.google.marker.CameraMarker
import com.egoriku.grodnoroads.guidance.screen.ui.google.marker.NavigationMarker
import com.egoriku.grodnoroads.guidance.screen.ui.google.marker.ReportsMarker
import com.egoriku.grodnoroads.guidance.screen.ui.google.rememberMapProperties
import com.egoriku.grodnoroads.guidance.screen.ui.google.rememberMarkerGenerator
import com.egoriku.grodnoroads.guidance.screen.ui.mode.DefaultOverlay
import com.egoriku.grodnoroads.guidance.screen.ui.mode.chooselocation.ChooseLocation
import com.egoriku.grodnoroads.guidance.screen.ui.mode.default.DefaultMode
import com.egoriku.grodnoroads.guidance.screen.ui.mode.drive.DriveMode
import com.egoriku.grodnoroads.guidance.screen.util.rememberOffsetUtil
import com.egoriku.grodnoroads.guidance.screen.util.rememberSnackbarMessageBuilder
import com.egoriku.grodnoroads.location.validateOrNull
import com.egoriku.grodnoroads.maps.compose.GoogleMap
import com.egoriku.grodnoroads.maps.compose.api.CameraMoveState
import com.egoriku.grodnoroads.maps.compose.api.ZoomLevelState
import com.egoriku.grodnoroads.maps.compose.core.CameraPosition
import com.egoriku.grodnoroads.maps.compose.core.Projection
import com.egoriku.grodnoroads.maps.compose.core.toScreenLatLng
import com.egoriku.grodnoroads.maps.compose.extension.projection
import com.egoriku.grodnoroads.maps.compose.impl.onMapScope
import com.egoriku.grodnoroads.maps.compose.updater.MapUpdater
import com.egoriku.grodnoroads.maps.compose.updater.NAVIGATION_CAMERA_TILT
import com.egoriku.grodnoroads.quicksettings.screen.QuickSettingsBottomSheet
import com.egoriku.grodnoroads.shared.models.MapEventType
import com.egoriku.grodnoroads.specialevent.screen.SpecialEventDialog
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidanceScreen(
    contentPadding: PaddingValues,
    component: GuidanceComponent,
    modifier: Modifier = Modifier,
    onBottomNavigationVisibilityChange: (Boolean) -> Unit
) {
    val updatedBottomNavigationVisibility by rememberUpdatedState(onBottomNavigationVisibilityChange)

    val snackbarMessageBuilder = rememberSnackbarMessageBuilder()
    val snackbarState = remember { SnackbarState() }

    val markerCache = koinInject<MarkerCache>()
    val soundController = koinInject<SoundController>()

    val iconGenerator = rememberMarkerGenerator()
    val offsetUtil = rememberOffsetUtil()

    val errorColor = MaterialTheme.colorScheme.error

    val specialEventSlot by component.specialEventComponent.specialEvents.collectAsState()
    specialEventSlot.onChild { dialogComponent ->
        SpecialEventDialog(
            eventType = dialogComponent.eventType,
            onClose = dialogComponent::dismiss
        )
    }

    LaunchedEffect(Unit) {
        component
            .notificationEvents
            .onEach {
                when (it) {
                    Notification.RepostingSuccess -> {
                        snackbarState.show(
                            SimpleMessage(
                                title = StringRes(Res.string.reporting_notification_sent),
                                imageVector = GrodnoRoads.Outlined.CheckCircle
                            )
                        )
                    }
                    Notification.GeneralError -> {
                        snackbarState.show(
                            SimpleMessage(
                                title = StringRes(Res.string.reporting_notification_error),
                                imageVector = GrodnoRoads.Outlined.Error,
                                tint = errorColor
                            )
                        )
                    }
                    Notification.ReportingDisabled -> {
                        snackbarState.show(
                            SimpleMessage(
                                title = StringRes(Res.string.reporting_notification_disabled),
                                imageVector = GrodnoRoads.Outlined.Error,
                                tint = errorColor
                            )
                        )
                    }
                    Notification.ReportingTooOften -> {
                        snackbarState.show(
                            SimpleMessage(
                                title = StringRes(Res.string.reporting_notification_too_often),
                                imageVector = GrodnoRoads.Outlined.Error,
                                tint = errorColor
                            )
                        )
                    }
                }
            }.launchIn(this)

        component.alertEvents
            .onEach {
                when (it) {
                    is AlertEvent.CameraLimit -> {
                        soundController.playCameraLimit(
                            id = it.id,
                            speedLimit = it.speedLimit,
                            cameraType = it.cameraType
                        )
                    }
                    is AlertEvent.IncidentAlert -> {
                        soundController.playIncident(
                            id = it.id,
                            mapEventType = it.mapEventType
                        )
                    }
                    is AlertEvent.OverSpeed -> {
                        soundController.playOverSpeed()
                    }
                    is AlertEvent.OverSpeedDouble -> {
                        soundController.playOverSpeedDouble(id = it.id)
                    }
                    is AlertEvent.VolumeChange -> {
                        soundController.setVolume(level = it.volume)
                        soundController.setLoudness(loudness = it.loudness)
                    }
                }
            }.launchIn(this)
    }

    Surface(modifier = modifier) {
        var cameraInfo by rememberMutableState<MapEvent.Camera?> { null }

        val alerts by component.alerts.collectAsState(initial = emptyList())
        val appMode by component.appMode.collectAsState(AppMode.Default)

        val location by component.lastLocation.collectAsState(LastLocation.None)
        val initialLocation by component.initialLocation.collectAsState(UNKNOWN_LOCATION)

        val mapConfig by component.mapConfig.collectAsState(initial = MapConfig.EMPTY)
        val mapEvents by component.mapEvents.collectAsState(initial = MapEvents())
        val mapBottomSheet by component.mapBottomSheet.collectAsState(initial = MapBottomSheet.None)
        val userCount by component.userCount.collectAsState(initial = 0)
        val speedLimit by component.speedLimit.collectAsState(initial = -1)
        val longPressInDriveMode by component.longPressReportingInDriveMode.collectAsState(false)

        when (val state = mapBottomSheet) {
            is MapBottomSheet.MarkerInfo -> {
                MarkerInfoBottomSheet(
                    reports = state.reports,
                    onConfirm = { component.confirmReport(state.reports) },
                    onClose = component::closeDialog
                )
            }
            is MapBottomSheet.QuickSettings -> {
                QuickSettingsBottomSheet(
                    component = component.quickSettingsComponent,
                    onClose = component::closeDialog
                )
            }
            is MapBottomSheet.None -> {}
        }

        val coroutineScope = rememberCoroutineScope()
        var cameraUpdatesJob by rememberMutableState<Job?> { null }

        var isMapLoaded by rememberMutableState { false }
        var isCameraMoving by rememberMutableState { false }
        var isCameraUpdatesEnabled by rememberMutableState { true }
        var idleZoomLevel by rememberMutableFloatState { -1f }

        var isRequestCurrentLocation by rememberMutableState { false }

        var cameraMoveState = remember<CameraMoveState> { CameraMoveState.Idle }

        val overlayVisible by remember {
            derivedStateOf { !isCameraUpdatesEnabled || appMode != AppMode.Drive }
        }

        val markerSize by remember {
            derivedStateOf {
                when {
                    idleZoomLevel < 0f -> Large // initial state, zoom not yet known
                    idleZoomLevel <= 8f -> Circle
                    idleZoomLevel <= 11f -> Small
                    else -> Large
                }
            }
        }

        var projection by rememberMutableState<Projection?> { null }
        var mapUpdater by rememberMutableState<MapUpdater?> { null }
        var mapBearing by rememberSaveable { mutableFloatStateOf(0f) }

        LaunchedEffect(mapUpdater, appMode) {
            val mapUpdater = mapUpdater
            if (appMode != AppMode.ChooseLocation && mapUpdater != null) {
                mapUpdater.mapLongClickEvents
                    .onEach {
                        component.longPressReporting(latLng = it)
                    }.launchIn(this)
            }
        }

        if (mapConfig != MapConfig.EMPTY && initialLocation != UNKNOWN_LOCATION) {
            val mapProperties =
                rememberMapProperties(
                    mapConfig = mapConfig,
                    appMode = appMode,
                    isRequestCurrentLocation = isRequestCurrentLocation
                )
            GoogleMap(
                backgroundColor = MaterialTheme.colorScheme.surface,
                contentPadding = contentPadding,
                mapProperties = mapProperties,
                onMapLoad = { map ->
                    projection = map.projection
                    isMapLoaded = true
                },
                cameraPositionProvider = {
                    CameraPosition(
                        target = initialLocation,
                        zoom = mapConfig.zoomLevel,
                        bearing = mapBearing,
                        tilt = if (appMode == AppMode.Drive) NAVIGATION_CAMERA_TILT.toFloat() else 0f
                    )
                },
                onMapUpdaterChange = { mapUpdater = it },
                onProjectionChange = {
                    if (appMode == AppMode.ChooseLocation) {
                        projection = it
                    }
                },
                onZoomChange = { zoomLevel ->
                    when (zoomLevel) {
                        is ZoomLevelState.Idle -> {
                            val zoom = zoomLevel.zoom

                            idleZoomLevel = zoom
                            component.setUserMapZoom(zoom)
                        }
                        is ZoomLevelState.Moving -> {
                            Unit
                        }
                    }
                },
                cameraMoveStateChange = { state ->
                    cameraMoveState = state

                    when (appMode) {
                        AppMode.ChooseLocation -> {
                            isCameraMoving = cameraMoveState == CameraMoveState.UserGesture
                        }
                        AppMode.Drive -> {
                            if (cameraMoveState == CameraMoveState.UserGesture) {
                                cameraUpdatesJob =
                                    coroutineScope.reLaunch(cameraUpdatesJob) {
                                        isCameraUpdatesEnabled = false
                                        delay(5000.milliseconds)
                                        isCameraUpdatesEnabled = true
                                    }
                            }
                        }
                        else -> {
                            isCameraUpdatesEnabled = true
                        }
                    }
                },
                onBearingChange = { bearing ->
                    mapBearing = bearing
                }
            )

            LaunchedEffect(location, appMode) {
                val mapUpdater = mapUpdater ?: return@LaunchedEffect
                if (location == LastLocation.None) return@LaunchedEffect

                when (appMode) {
                    AppMode.Drive -> {
                        if (cameraMoveState == CameraMoveState.Animating) return@LaunchedEffect

                        if (!isCameraUpdatesEnabled || cameraInfo != null || mapBottomSheet != MapBottomSheet.None ||
                            longPressInDriveMode
                        ) {
                            return@LaunchedEffect
                        }

                        mapUpdater.animateCamera(
                            target = location.latLng,
                            zoom = mapConfig.zoomLevel,
                            bearing = location.bearing
                        )
                    }
                    else -> {}
                }
            }

            LaunchedEffect(appMode) {
                when (appMode) {
                    AppMode.Default -> {
                        mapUpdater.onMapScope {
                            resetLastLocation()
                            animateZoom(mapConfig.zoomLevel)
                        }
                    }
                    AppMode.ChooseLocation -> {
                        if (location != LastLocation.None) {
                            mapUpdater.onMapScope {
                                resetLastLocation()
                                animateTarget(
                                    target = location.latLng,
                                    zoom = mapConfig.zoomLevel,
                                    bearing = mapBearing
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }

            LaunchedEffect(location, isRequestCurrentLocation) {
                if (location == LastLocation.None) return@LaunchedEffect

                if (isRequestCurrentLocation) {
                    mapUpdater.onMapScope {
                        animateTarget(
                            target = location.latLng,
                            bearing = location.bearing,
                            zoom = if (appMode == AppMode.Default) 14.5f else null,
                            onFinish = { isRequestCurrentLocation = false },
                            onCancel = { isRequestCurrentLocation = false }
                        )
                    }
                }
            }

            LaunchedEffect(appMode) {
                when (appMode) {
                    AppMode.Default -> {
                        updatedBottomNavigationVisibility(true)
                    }
                    AppMode.Drive, AppMode.ChooseLocation -> {
                        updatedBottomNavigationVisibility(
                            false
                        )
                    }
                }
            }
            mapUpdater.onMapScope {
                if (appMode == AppMode.Drive && location != LastLocation.None) {
                    NavigationMarker(
                        position = location.latLng,
                        icon = { markerCache.getOrPut(NavigationArrow) }
                    )
                }

                mapEvents.data.forEach { mapEvent ->
                    when (mapEvent) {
                        is MapEvent.Camera -> {
                            when (mapEvent) {
                                is StationaryCamera -> {
                                    CameraMarker(
                                        position = mapEvent.position,
                                        markerSize = markerSize,
                                        icon = {
                                            when (markerSize) {
                                                Large -> markerCache.getOrPut(Stationary)
                                                Small -> markerCache.getOrPut(StationarySmall)
                                                Circle -> markerCache.getOrPutCircle(Stationary)
                                            }
                                        },
                                        onClick = { cameraInfo = mapEvent },
                                        zIndex = 1f
                                    )
                                }
                                is MediumSpeedCamera -> {
                                    CameraMarker(
                                        position = mapEvent.position,
                                        markerSize = markerSize,
                                        icon = {
                                            when (markerSize) {
                                                Large -> markerCache.getOrPut(MediumSpeed)
                                                Small -> markerCache.getOrPut(MediumSpeedSmall)
                                                Circle -> markerCache.getOrPutCircle(MediumSpeed)
                                            }
                                        },
                                        onClick = { cameraInfo = mapEvent },
                                        zIndex = 1f
                                    )
                                }
                                is MobileCamera -> {
                                    CameraMarker(
                                        position = mapEvent.position,
                                        markerSize = markerSize,
                                        icon = {
                                            when (markerSize) {
                                                Large -> markerCache.getOrPut(Mobile)
                                                Small -> markerCache.getOrPut(MobileSmall)
                                                Circle -> markerCache.getOrPutCircle(Mobile)
                                            }
                                        },
                                        onClick = { cameraInfo = mapEvent },
                                        zIndex = 2f
                                    )
                                }
                            }
                        }
                        is MapEvent.Reports -> {
                            ReportsMarker(
                                position = mapEvent.position,
                                markerSize = markerSize,
                                message = mapEvent.markerMessage,
                                iconProvider = {
                                    mapEvent.mapEventType
                                        .toAvailableMarker()
                                        ?.let(markerCache::getOrPut)
                                },
                                circleIconProvider = {
                                    mapEvent.mapEventType
                                        .toAvailableMarker()
                                        ?.let(markerCache::getOrPutCircle)
                                },
                                markerGenerator = { iconGenerator },
                                onClick = { component.showMarkerInfoDialog(mapEvent) },
                                zIndex = 3f
                            )
                        }
                    }
                }
            }
        }

        FadeInOutAnimatedVisibility(visible = isMapLoaded) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .thenIf(mapConfig.keepScreenOn) {
                            keepScreenOn()
                        }
            ) {
                AnimatedContent(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .padding(contentPadding),
                    targetState = appMode,
                    label = "app_mode"
                ) { state ->
                    when (state) {
                        AppMode.Default -> {
                            DefaultMode(
                                onLocationRequestStateChange = {
                                    val message = snackbarMessageBuilder.handleDriveModeRequest(it)

                                    if (message == null) {
                                        component.startDriveMode()
                                    } else {
                                        coroutineScope.launch {
                                            snackbarState.show(message)
                                        }
                                    }
                                },
                                openReportFlow = component::switchToChooseLocationFlow
                            )
                        }
                        AppMode.Drive -> {
                            DriveMode(
                                back = component::stopDriveMode,
                                openChooseLocation = component::switchToChooseLocationFlow
                            )
                        }
                        AppMode.ChooseLocation -> {
                            ChooseLocation(
                                isCameraMoving = isCameraMoving,
                                markerVerticalOffset = (contentPadding.calculateBottomPadding() - contentPadding.calculateTopPadding()) / 2,
                                onCancel = component::cancelChooseLocationFlow,
                                onLocationSelect = { offset ->
                                    val latLng =
                                        projection
                                            ?.toScreenLatLng(point = offsetUtil.offsetToPoint(offset))
                                            ?.validateOrNull()
                                            ?: return@ChooseLocation
                                    component.startReporting(latLng)
                                }
                            )
                        }
                    }
                }
                UsersCount(
                    count = userCount,
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 4.dp, end = 16.dp)
                            .padding(contentPadding)
                )
                FadeInOutAnimatedVisibility(
                    modifier =
                        Modifier
                            .padding(contentPadding)
                            .align(OffsetAlignment(xOffset = 1f, yOffset = 0.45f)),
                    visible = overlayVisible
                ) {
                    MapOverlayActions(
                        modifier = Modifier.padding(end = 16.dp),
                        zoomIn = { mapUpdater?.zoomIn() },
                        zoomOut = { mapUpdater?.zoomOut() },
                        rotateToNorth = { mapUpdater?.rotateToNorth() },
                        bearing = mapBearing,
                        appMode = appMode,
                        onLocationRequestStateChange = {
                            if (appMode == AppMode.Drive && location.latLng != LastLocation.None) {
                                mapUpdater.onMapScope {
                                    animateCurrentLocation(
                                        target = location.latLng,
                                        zoom = mapConfig.zoomLevel,
                                        bearing = location.bearing
                                    )
                                }
                            } else {
                                val message =
                                    snackbarMessageBuilder.handleCurrentLocationRequest(it)
                                if (message == null) {
                                    isRequestCurrentLocation = true
                                    component.requestCurrentLocation()
                                } else {
                                    coroutineScope.launch {
                                        snackbarState.show(message)
                                    }
                                }
                            }
                        }
                    )
                }
                DefaultOverlay(
                    contentPadding = contentPadding,
                    isOverlayVisible = overlayVisible,
                    isDriveMode = appMode == AppMode.Drive,
                    currentSpeed = location.speed,
                    speedLimit = speedLimit,
                    alerts = alerts,
                    onOpenQuickSettings = component::openQuickSettings
                )
                if (mapConfig.showMapDebugOverlay) {
                    MapDebugOverlay(
                        modifier =
                            Modifier
                                .align(Alignment.TopCenter)
                                .padding(contentPadding),
                        mapZoom = idleZoomLevel,
                        targetZoom = mapConfig.zoomLevel
                    )
                }
                SnackbarHost(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(contentPadding),
                    hostState = snackbarState,
                    paddingValues = PaddingValues(16.dp)
                )
            }
        }

        ModalBottomSheet(
            data = cameraInfo,
            onDismissRequest = { cameraInfo = null },
            content = { CameraInfo(it) }
        )
        InAppUpdateHandle(
            onDownload = {
                coroutineScope.launch {
                    snackbarState.show(
                        ActionMessage(
                            title = StringRes(Res.string.snackbar_in_app_update_install),
                            onAction = it
                        )
                    )
                }
            }
        )
    }
}

private fun MapEventType.toAvailableMarker(): MarkerCache.AvailableMarkers? {
    return when (this) {
        MapEventType.TrafficPolice -> Police
        MapEventType.RoadIncident -> RoadIncident
        MapEventType.CarCrash -> CarCrash
        MapEventType.TrafficJam -> TrafficJam
        MapEventType.WildAnimals -> WildAnimals
        MapEventType.Unsupported -> null
    }
}
