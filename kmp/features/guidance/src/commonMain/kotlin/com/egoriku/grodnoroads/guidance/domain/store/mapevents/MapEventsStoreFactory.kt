package com.egoriku.grodnoroads.guidance.domain.store.mapevents

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import com.egoriku.grodnoroads.crashlytics.shared.CrashlyticsTracker
import com.egoriku.grodnoroads.extensions.DateTime
import com.egoriku.grodnoroads.extensions.common.ResultOf.Failure
import com.egoriku.grodnoroads.extensions.common.ResultOf.Success
import com.egoriku.grodnoroads.extensions.coroutines.smartJob
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent.Camera.MediumSpeedCamera
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent.Camera.MobileCamera
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent.Camera.StationaryCamera
import com.egoriku.grodnoroads.guidance.domain.model.MapEvent.Reports
import com.egoriku.grodnoroads.guidance.domain.repository.MediumSpeedCameraRepository
import com.egoriku.grodnoroads.guidance.domain.repository.MobileCameraRepository
import com.egoriku.grodnoroads.guidance.domain.repository.ReportsRepository
import com.egoriku.grodnoroads.guidance.domain.repository.StationaryCameraRepository
import com.egoriku.grodnoroads.guidance.domain.repository.UserCountRepository
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore.Message
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore.Message.OnMediumSpeed
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore.Message.OnMobileCamera
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore.Message.OnNewReports
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore.Message.OnStationary
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore.Message.OnUpdateFilterTime
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore.Message.OnUserCount
import com.egoriku.grodnoroads.guidance.domain.store.mapevents.MapEventsStore.State
import com.egoriku.grodnoroads.logger.logD
import com.egoriku.grodnoroads.shared.persistent.map.filtering.filteringMarkers
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class MapEventsStoreFactory(
    private val storeFactory: StoreFactory,
    private val mobileCameraRepository: MobileCameraRepository,
    private val mediumSpeedCameraRepository: MediumSpeedCameraRepository,
    private val stationaryCameraRepository: StationaryCameraRepository,
    private val userCountRepository: UserCountRepository,
    private val reportsRepository: ReportsRepository,
    private val crashlyticsTracker: CrashlyticsTracker,
    private val dataStore: DataStore<Preferences>
) {
    private val currentTime: Long
        get() = DateTime.currentTimeMillis()

    fun create(): MapEventsStore =
        object :
            MapEventsStore,
            Store<Nothing, State, Nothing> by storeFactory.create(
                initialState = State(),
                executorFactory =
                    coroutineExecutorFactory(Dispatchers.Main) {
                        var reports by smartJob()

                        onAction<Unit> {
                            dataStore.data
                                .map { it.filteringMarkers.timeInMilliseconds }
                                .distinctUntilChanged()
                                .onEach { time ->
                                    dispatch(OnUpdateFilterTime(time))

                                    reports =
                                        launch {
                                            subscribeForReports(
                                                onLoaded = { list ->
                                                    val filterTime = currentTime - time
                                                    dispatch(OnNewReports(data = list.filter { it.timestamp >= filterTime }))
                                                }
                                            )
                                        }
                                }.launchIn(this)

                            launch {
                                subscribeForStationaryCameras {
                                    dispatch(OnStationary(data = it))
                                }
                            }
                            launch {
                                subscribeForMediumSpeedCameras {
                                    dispatch(OnMediumSpeed(data = it))
                                }
                            }
                            launch {
                                subscribeForMobileCameras {
                                    dispatch(OnMobileCamera(data = it))
                                }
                            }
                            launch {
                                subscribeForUserCount {
                                    dispatch(OnUserCount(data = it))
                                }
                            }
                            launch {
                                while (true) {
                                    delay(2.minutes)

                                    val filterTime = currentTime - state().filterEventsTime
                                    dispatch(OnNewReports(state().reports.filter { it.timestamp >= filterTime }))
                                }
                            }
                        }
                    },
                bootstrapper = SimpleBootstrapper(Unit),
                reducer = { message: Message ->
                    when (message) {
                        is OnStationary -> copy(stationaryCameras = message.data)
                        is OnMediumSpeed -> copy(mediumSpeedCameras = message.data)
                        is OnNewReports -> copy(reports = message.data)
                        is OnMobileCamera -> copy(mobileCameras = message.data)
                        is OnUserCount -> copy(userCount = message.data)
                        is OnUpdateFilterTime -> copy(filterEventsTime = message.time)
                    }
                }
            ) {}

    private suspend fun subscribeForMobileCameras(onLoaded: (List<MobileCamera>) -> Unit) {
        mobileCameraRepository.loadAsFlow().collect { result ->
            when (result) {
                is Success -> {
                    onLoaded(result.value)
                }
                is Failure -> {
                    crashlyticsTracker.recordException(result.throwable).also {
                        logD("Error loading Mobile: ${result.throwable.message}")
                    }
                }
            }
        }
    }

    private suspend fun subscribeForMediumSpeedCameras(onLoaded: (List<MediumSpeedCamera>) -> Unit) {
        mediumSpeedCameraRepository.loadAsFlow().collect { result ->
            when (result) {
                is Success -> {
                    onLoaded(result.value)
                }
                is Failure -> {
                    crashlyticsTracker.recordException(result.throwable).also {
                        logD("Error loading Medium speed: ${result.throwable.message}")
                    }
                }
            }
        }
    }

    private suspend fun subscribeForReports(onLoaded: (List<Reports>) -> Unit) {
        reportsRepository
            .loadAsFlow()
            .collect { result ->
                when (result) {
                    is Success -> {
                        onLoaded(result.value)
                    }
                    is Failure -> {
                        crashlyticsTracker.recordException(result.throwable).also {
                            logD("Error loading Reports: ${result.throwable.message}")
                        }
                    }
                }
            }
    }

    private suspend fun subscribeForStationaryCameras(onLoaded: (List<StationaryCamera>) -> Unit) {
        stationaryCameraRepository.loadAsFlow().collect { result ->
            when (result) {
                is Success -> {
                    onLoaded(result.value)
                }
                is Failure -> {
                    crashlyticsTracker.recordException(result.throwable).also {
                        logD("Error loading stationary: ${result.throwable.message}")
                    }
                }
            }
        }
    }

    private suspend fun subscribeForUserCount(onLoaded: (Int) -> Unit) {
        userCountRepository.loadAsFlow().collect { result ->
            when (result) {
                is Success -> {
                    onLoaded(result.value)
                }
                is Failure -> {
                    crashlyticsTracker.recordException(result.throwable).also {
                        logD("Error loading user count: ${result.throwable.message}")
                    }
                }
            }
        }
    }
}
