package com.example.openstreetmapproject

import android.Manifest
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker



class SimpleLocActivity : AppCompatActivity() {
    var isSatellite: Boolean = false
    lateinit var mapviewsimpleloc: MapView
    lateinit var btnToggle: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_simple_loc)

        Configuration.getInstance().load(applicationContext,getSharedPreferences("osmdroid_settings",MODE_PRIVATE))

        mapviewsimpleloc = findViewById<MapView>(R.id.mapviewsimpleloc)
        btnToggle = findViewById<Button>(R.id.btnToggle)


        initMap()

        btnToggle.setOnClickListener {
            if(isSatellite)
            {
                mapviewsimpleloc.setTileSource(TileSourceFactory.MAPNIK)
                btnToggle.text = "Satellite View"
            }
            else{
                mapviewsimpleloc.setTileSource(TileSourceFactory.USGS_SAT)
                btnToggle.text = "Normal view"
            }
            isSatellite != isSatellite
        }
    }



    private fun initMap() {
        mapviewsimpleloc.setTileSource(TileSourceFactory.MAPNIK)
        mapviewsimpleloc.setMultiTouchControls(true)
        mapviewsimpleloc.controller.setZoom(15.0)

        val startPoint = GeoPoint(33.64376848347907, 73.07922005573494)
        mapviewsimpleloc.controller.setCenter(startPoint)

        val startMarker = Marker(mapviewsimpleloc)
        startMarker.position = startPoint
        startMarker.title = "Barani Institute of Information Technology"
        startMarker.subDescription = "The location where we are right now"

        mapviewsimpleloc.overlays.add(startMarker)
    }

    override fun onPause() {
        super.onPause()
        mapviewsimpleloc.onPause()
    }

    override fun onResume() {
        super.onResume()
        mapviewsimpleloc.onResume()
    }
}