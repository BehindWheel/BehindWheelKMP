package com.egoriku.grodnoroads.guidance.domain.store.location

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineExecutorFactory
import com.egoriku.grodnoroads.extensions.coroutines.smartJob
import com.egoriku.grodnoroads.guidance.domain.model.LastLocation
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Intent
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Intent.InvalidateLocation
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Intent.RequestCurrentLocation
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Intent.SetUserLocation
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Intent.StartLocationUpdates
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Intent.StopLocationUpdates
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Label
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.Message
import com.egoriku.grodnoroads.guidance.domain.store.location.LocationStore.State
import com.egoriku.grodnoroads.shared.geolocation.LocationService
import com.egoriku.grodnoroads.shared.persistent.map.location.defaultCity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class LocationStoreFactory(
    private val storeFactory: StoreFactory,
    private val locationService: LocationService,
    private val dataStore: DataStore<Preferences>
) {
    fun create(): LocationStore =
        object :
            LocationStore,
            Store<Intent, State, Label> by storeFactory.create(
                initialState = State(),
                executorFactory =
                    coroutineExecutorFactory(Dispatchers.Main) {
                        var locationJob by smartJob()

                        onAction<Unit> {
                            launch {
                                val lastLocation = locationService.getLastKnownLocation()

                                if (lastLocation != null) {
                                    dispatch(Message.OnInitialLocation(lastLocation.latLng))
                                } else {
                                    dataStore.data
                                        .map { it.defaultCity }
                                        .distinctUntilChanged()
                                        .onEach { dispatch(Message.OnInitialLocation(it.latLng)) }
                                        .launchIn(this)
                                }
                            }
                        }
                        onIntent<StartLocationUpdates> {
                            dispatch(Message.OnNewLocation(LastLocation.None))

                            locationJob =
                                launch {
                                    locationService
                                        .locationUpdates()
                                        .filterNotNull()
                                        .map { LastLocation(it.latLng, it.bearing, it.speed) }
                                        .collect {
                                            dispatch(Message.OnNewLocation(lastLocation = it))
                                            dispatch(Message.OnInitialLocation(it.latLng))

                                            publish(Label.NewLocation(it.latLng, it.speed))
                                        }
                                }
                        }
                        onIntent<StopLocationUpdates> {
                            locationJob?.cancel()
                            locationJob = null
                        }
                        onIntent<RequestCurrentLocation> {
                            launch {
                                val location = locationService.requestCurrentLocation()

                                if (location != null) {
                                    dispatch(
                                        Message.OnNewLocation(
                                            lastLocation =
                                                LastLocation(
                                                    latLng = location.latLng,
                                                    bearing = location.bearing,
                                                    speed = location.speed
                                                )
                                        )
                                    )
                                }
                            }
                        }
                        onIntent<SetUserLocation> {
                            dispatch(
                                Message.OnUserLocation(
                                    lastLocation =
                                        LastLocation(
                                            latLng = it.latLng,
                                            bearing = 0f,
                                            speed = 0
                                        )
                                )
                            )
                        }
                        onIntent<InvalidateLocation> {
                            dispatch(Message.OnNewLocation(lastLocation = state().userLocation))
                        }
                    },
                bootstrapper = SimpleBootstrapper(Unit),
                reducer = { message: Message ->
                    when (message) {
                        is Message.OnNewLocation -> copy(lastLocation = message.lastLocation)
                        is Message.OnUserLocation -> copy(userLocation = message.lastLocation)
                        is Message.OnInitialLocation -> copy(initialLocation = message.latLng)
                    }
                }
            ) {}
}
