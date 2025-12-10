package com.example.openstreetmapproject


import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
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
import org.osmdroid.views.overlay.Polygon

class CurrentLocation : AppCompatActivity() {
    lateinit var mapView: MapView
    lateinit var fusedlocation : FusedLocationProviderClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_current_location)

        Configuration.getInstance().load(this,
            getSharedPreferences("osmdroid_settings",MODE_PRIVATE))
        mapView  = findViewById<MapView>(R.id.mapviewcurrentlocation)
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(15.0)
        val centerPoint = GeoPoint(33.58811671869168, 73.06071986824976)
        mapView.controller.setCenter(centerPoint)

        fusedlocation = LocationServices.getFusedLocationProviderClient(this)

        val cts = com.google.android.gms.tasks.CancellationTokenSource()
        val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION)
        if(ActivityCompat.checkSelfPermission(this, permissions[0]) != PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, permissions[1]) != PackageManager.PERMISSION_GRANTED
        )
        {
            ActivityCompat.requestPermissions(this, permissions,100)
        }
        val currentLocation = fusedlocation.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,cts.token)
        currentLocation.addOnSuccessListener(OnSuccessListener<Location>{
            location ->
            if(location != null){
                val lat = location.latitude
                val lon = location.longitude
                val currentLocation = GeoPoint(lat, lon)
                mapView.controller.setCenter(currentLocation)

                val marker = Marker(mapView)
                marker.title = "You are here"
                marker.position = currentLocation
                mapView.overlays.add(marker)
            }
        })
    }
}