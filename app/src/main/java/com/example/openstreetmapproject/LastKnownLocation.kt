package com.example.openstreetmapproject

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.OnSuccessListener
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

class LastKnownLocation : AppCompatActivity() {
    lateinit var mapView: MapView
    lateinit var fusedLocation: FusedLocationProviderClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_last_known_location)
        mapView = findViewById<MapView>(R.id.mapviewlastknown)
        Configuration.getInstance().load(applicationContext,getSharedPreferences("osmdroid_settings",MODE_PRIVATE))

        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        val startpoint = GeoPoint(33.0,72.0)
        mapView.controller.setCenter(startpoint)
        mapView.controller.setZoom(15.0)

        fusedLocation = LocationServices.getFusedLocationProviderClient(this)
        val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if(ActivityCompat.checkSelfPermission(this, permissions[0]) != PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, permissions[1]) != PackageManager.PERMISSION_GRANTED)
        {
            ActivityCompat.requestPermissions(this, permissions, 100)
        }
//        val cancellationToken = com.google.android.gms.tasks.CancellationTokenSource()
//        val task = fusedLocation.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
//            cancellationToken.token)
        val task = fusedLocation.lastLocation
        Log.d("Last Location Null Check", "${task}")

        task.addOnSuccessListener(OnSuccessListener<Location> { location ->
            if(location != null){
                val lat = location.latitude
                val lon = location.longitude
                Log.d("CurrentLoc", "${lat},${lon}")
                val gPoint = GeoPoint(lat,lon)
                mapView.controller.setCenter(gPoint)
                mapView.controller.setZoom(15.0)

                val marker = Marker(mapView)
                marker.position = gPoint
                marker.title = "Current Position"
                mapView.overlays.add(marker)
            } else{
                //                    Toast.makeText(this, "Location not found", Toast.LENGTH_LONG).show()
                Log.d("Location Cache Check?", "Null")
            }
        })

    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String?>,
        grantResults: IntArray,
        deviceId: Int
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId)
        if(requestCode == 100){
            if(grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                Log.d("Permission", "granted")
            }
            else{
                Log.d("Permission", "Rejected")
            }
        }
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

}