package com.cakecom.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.cakecom.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

class SharedMapFragment(context: Context? = null) : Fragment() {

    private lateinit var mapView: MapView
    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val destinationLatLng = LatLng(
        DestinationLatLng.DestinationLat,
        DestinationLatLng.DestinationLng
    ) // Example: New Delhi
    private val LOCATION_PERMISSION_REQUEST_CODE = 100

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_shared_map, container, false)
        mapView = view.findViewById(R.id.mapView)
        mapView.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mapView.getMapAsync { map ->
            googleMap = map
            setupMap()
        }
    }

    private fun setupMap() {
        if (hasLocationPermission()) {
            if (context?.let {
                    ActivityCompat.checkSelfPermission(
                        it,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                } != PackageManager.PERMISSION_GRANTED && context?.let {
                    ActivityCompat.checkSelfPermission(
                        it,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                } != PackageManager.PERMISSION_GRANTED
            ) {

                return
            }
            googleMap.isMyLocationEnabled = true
            fetchCurrentLocation {
                var currentLatLng =
                    LatLng(DestinationLatLng.currentLat, DestinationLatLng.currentLng)
                // DestinationLatLng.currentLat = currentLatLng.latitude
                //DestinationLatLng.currentLng = currentLatLng.longitude
                // Add current location marker
                googleMap.addMarker(
                    MarkerOptions().position(currentLatLng).title("Your Location")
                )
                // Add destination marker
                googleMap.addMarker(
                    MarkerOptions().position(destinationLatLng).title("Bakery's location")
                )
                // Adjust camera bounds
                googleMap.moveCamera(
                    CameraUpdateFactory.newLatLngBounds(
                        LatLngBounds.builder()
                            .include(currentLatLng)
                            .include(destinationLatLng)
                            .build(),
                        100 // Padding
                    )
                )
                // Draw polyline
                drawRoute(currentLatLng, destinationLatLng)
            }
        } else {
            requestLocationPermission()
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            requireActivity(),
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    private fun fetchCurrentLocation(onLocationFetched: (LatLng) -> Unit) {
        if (hasLocationPermission()) {
            if (context?.let {
                    ActivityCompat.checkSelfPermission(
                        it,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                } != PackageManager.PERMISSION_GRANTED && context?.let {
                    ActivityCompat.checkSelfPermission(
                        it,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                } != PackageManager.PERMISSION_GRANTED
            ) {

                return
            }
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    onLocationFetched(LatLng(location.latitude, location.longitude))
                } else {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.unable_to_fetch_current_location),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    var polylineOptions :PolylineOptions?=null
     fun drawRoute(currentLatLng: LatLng, destinationLatLng: LatLng) {
         polylineOptions = PolylineOptions()
            .add(currentLatLng)
            .add(destinationLatLng)
            .color(Color.BLUE)
            .width(8f)
        googleMap.addPolyline(polylineOptions!!)
    }
    fun removePoly(currentLatLng:LatLng){
        googleMap.clear()
        googleMap.addMarker(
            MarkerOptions().position(currentLatLng).title("Your Location")
        )
        // Add destination marker
        googleMap.addMarker(
            MarkerOptions().position(destinationLatLng).title("Bakery's location")
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                setupMap()
            } else {
                Toast.makeText(requireContext(),
                    getString(R.string.location_permission_denied), Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        if (::mapView.isInitialized) {
            mapView.onPause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::mapView.isInitialized) {
            mapView.onDestroy()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        if (::mapView.isInitialized) {
            mapView.onLowMemory()
        }
    }
}

object DestinationLatLng {
    var DestinationLat = 29.28830146789550
    var DestinationLng = 47.97100830078125
    var currentLat = 0.0
    var currentLng = 0.0

}

