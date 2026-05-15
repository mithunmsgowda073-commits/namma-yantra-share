package com.nammyantra.app

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.nammyantra.app.ui.NammaNavGraph
import com.nammyantra.app.ui.theme.NammaYantraTheme
import com.nammyantra.app.viewmodel.AppViewModel
import kotlinx.coroutines.*
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val vm: AppViewModel by viewModels()
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) startLocationUpdates() else vm.onLocationDenied()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setContent {
            NammaYantraTheme {
                NammaNavGraph(vm = vm)
            }
        }

        requestLocationOrStart()
    }

    private fun requestLocationOrStart() {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates()
        } else {
            locationPermissionRequest.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    @Suppress("MissingPermission")
    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY, 30_000L
        ).setMinUpdateIntervalMillis(10_000L).build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                // Reverse geocode on IO thread
                CoroutineScope(Dispatchers.IO).launch {
                    val label = reverseGeocode(loc.latitude, loc.longitude)
                    withContext(Dispatchers.Main) {
                        vm.onLocationUpdate(loc, label)
                    }
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(request, locationCallback!!, mainLooper)

        // Also fetch last known immediately
        fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                CoroutineScope(Dispatchers.IO).launch {
                    val label = reverseGeocode(loc.latitude, loc.longitude)
                    withContext(Dispatchers.Main) { vm.onLocationUpdate(loc, label) }
                }
            }
        }
    }

    private fun reverseGeocode(lat: Double, lng: Double): String {
        return try {
            val geo = Geocoder(this, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geo.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                listOfNotNull(
                    addr.subLocality ?: addr.locality,
                    addr.subAdminArea ?: addr.adminArea
                ).take(2).joinToString(", ").ifEmpty { "Karnataka" }
            } else "Karnataka"
        } catch (e: Exception) {
            "Karnataka"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        locationCallback?.let { fusedLocationClient.removeLocationUpdates(it) }
    }
}
