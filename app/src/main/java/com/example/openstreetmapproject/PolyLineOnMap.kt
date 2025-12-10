package com.example.openstreetmapproject

import android.graphics.Color
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.MotionEvent
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

class PolyLineOnMap : AppCompatActivity() {
    lateinit var map: MapView
    private val geoPoints = mutableListOf<GeoPoint>()
    private lateinit var polygon: Polygon
    private var circle: Polygon? = null
    lateinit var btnToggle: ToggleButton
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_poly_line_on_map)

        map = findViewById<MapView>(R.id.mapviewPolyline)
        btnToggle = findViewById<ToggleButton>(R.id.btnPolylineToggle)

        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        val startPoint = GeoPoint(33.64376848347907, 73.07922005573494)
        map.controller.setCenter(startPoint)
        map.controller.setZoom(12.0)

        Configuration.getInstance().load(this, getSharedPreferences("osmdroid_settings",MODE_PRIVATE))


        map.overlays.clear()

        btnToggle.setOnClickListener { view ->
            if(btnToggle.isChecked) {
                map.setOnTouchListener { _, event ->
                    if (event.action == MotionEvent.ACTION_UP) {
                        val proj = map.projection
                        val touchedPoint = proj.fromPixels(event.x.toInt(), event.y.toInt()) as GeoPoint

                        addMarker(touchedPoint)
                        updatePolygon()
                    }
                    false
                }
            }
            else{
                map.setOnTouchListener { _, event ->
                    if (event.action == MotionEvent.ACTION_UP) {
                        val projection = map.projection
                        val tappedPoint = projection.fromPixels(
                            event.x.toInt(),
                            event.y.toInt()
                        ) as GeoPoint

                        drawCircle(tappedPoint, 50000.0) // radius = 50 km = 50,000 meters
                    }
                    false
                }
            }
        }
    }

    private fun updatePolygon() {
        // Remove old polygon
        if (::polygon.isInitialized) {
            map.overlays.remove(polygon)
        }

        // Minimum 3 points required
        if (geoPoints.size < 3) return

        polygon = Polygon()
        polygon.points = geoPoints
        polygon.fillColor = 0x12121212  // Transparent fill
        polygon.strokeColor = Color.RED
        polygon.strokeWidth = 3f

        map.overlays.add(polygon)
        map.invalidate()
    }

    private fun addMarker(point: GeoPoint) {
        val marker = Marker(map)
        marker.position = point
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        map.overlays.add(marker)

        geoPoints.add(point)
        map.invalidate()
    }

    private fun drawCircle(center: GeoPoint, radiusMeters: Double) {
        // Remove previous circle
        circle?.let { map.overlays.remove(it) }

        circle = Polygon().apply {
            points = Polygon.pointsAsCircle(center, radiusMeters)
            fillColor = 0x30FF0000      // transparent red fill
            strokeColor = Color.RED
            strokeWidth = 3f
        }

        map.overlays.add(circle)
        map.invalidate()
    }
}