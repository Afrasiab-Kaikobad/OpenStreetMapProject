package com.example.openstreetmapproject

import android.graphics.Color
import android.os.Bundle
import android.os.Looper
import android.view.MotionEvent
import android.widget.RadioButton
import android.widget.Toast
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import kotlin.coroutines.coroutineContext

class TrackingDemo : AppCompatActivity() {

    lateinit var map: MapView
    private val geoPoints = mutableListOf<GeoPoint>()
    private lateinit var polygon: Polygon
    private var circle: Polygon? = null
    lateinit var btnDrawingToggle: ToggleButton
    lateinit var btnDemoToggleButton: ToggleButton
    lateinit var rbPolygon: RadioButton
    lateinit var rbCircle: RadioButton
    var isPolygon = true
    var isDrawing = true
    var isTracking = true


    private val fencePoints = mutableListOf<GeoPoint>()
    private val routePoints = mutableListOf<GeoPoint>()

    private lateinit var fencePolygon: Polygon
    private lateinit var routePolyline: Polyline
    private lateinit var vehicleMarker: Marker

    private var isInsideFence = false
    private var currentIndex = 0
    private var simulationRunning = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tracking_demo)
        map = findViewById<MapView>(R.id.mapviewTracking)
        btnDrawingToggle = findViewById<ToggleButton>(R.id.btnDrawingToggle)
        btnDemoToggleButton = findViewById<ToggleButton>(R.id.btnDemoToggle)
        rbPolygon = findViewById<RadioButton>(R.id.rbPolygonTracking)
        rbCircle = findViewById<RadioButton>(R.id.rbCircleTracking)

        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        val startPoint = GeoPoint(33.64376848347907, 73.07922005573494)
        map.controller.setCenter(startPoint)
        map.controller.setZoom(12.0)

        Configuration.getInstance().load(this, getSharedPreferences("osmdroid_settings",MODE_PRIVATE))


        map.overlays.clear()

        rbPolygon.setOnCheckedChangeListener { button, checked ->
            if(checked) {
                isPolygon = true
            }
        }
        rbCircle.setOnCheckedChangeListener { button, checked ->
            if(checked){
                isPolygon = false
            }
        }
        btnDrawingToggle.setOnCheckedChangeListener { button, checked ->
            if(checked)
                isDrawing = false
            else
                isDrawing = true
        }

        btnDemoToggleButton.setOnCheckedChangeListener { button, checked ->
            val prevIsDrawing = isDrawing
            val prevIsPolygon = isPolygon
            if(checked){
                isDrawing = false
                isPolygon = false
                isTracking = false
                initVehicleMarker()
                simulationRunning = true
                startSimulation()
            }
            else{
                isDrawing = prevIsDrawing
                isPolygon = prevIsPolygon
                isTracking = true
            }
        }


        map.setOnTouchListener { _, event ->

            if(isDrawing){
                if(isPolygon){
                    if (event.action == MotionEvent.ACTION_UP) {
                        val proj = map.projection
                        val touchedPoint = proj.fromPixels(event.x.toInt(), event.y.toInt()) as GeoPoint

                        addMarker(touchedPoint)
                        updatePolygon()
                    }
                }
                else {
                    if (event.action == MotionEvent.ACTION_UP) {
                        val projection = map.projection
                        val tappedPoint = projection.fromPixels(
                            event.x.toInt(),
                            event.y.toInt()
                        ) as GeoPoint

                        drawCircle(
                            tappedPoint,
                            50000.0
                        ) // radius = 50 km = 50,000 meters
                    }
                }
            }
            else{
                if(isTracking) {
                    if (event.action == MotionEvent.ACTION_UP) {
                        val proj = map.projection
                        val touchedPoint =
                            proj.fromPixels(event.x.toInt(), event.y.toInt()) as GeoPoint

                        addRoutePoints(touchedPoint)
                    }
                }
            }
            false
        }

    }

    private fun addRoutePoints(point: GeoPoint) {
        routePoints.add(point)

        if (::routePolyline.isInitialized) {
            map.overlays.remove(routePolyline)
        }

        routePolyline = Polyline().apply {
            setPoints(routePoints)
            outlinePaint.color = Color.BLUE
            outlinePaint.strokeWidth = 5f
        }

        map.overlays.add(routePolyline)
        map.invalidate()
    }

    private fun updatePolygon() {
        // Remove old polygon
//        polygon.let{ map.overlays.remove(it)}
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
    fun initVehicleMarker() {
        if (routePoints.isEmpty()) return

        vehicleMarker = Marker(map).apply {
            position = routePoints.first()
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            icon = resources.getDrawable(R.drawable.carrot_01, null)
        }

        map.overlays.add(vehicleMarker)
    }

    private fun startSimulation() {
        if (routePoints.size < 2) return

        simulationRunning = true
        currentIndex = 0

        CoroutineScope(Dispatchers.Default).launch {

            while(simulationRunning){
                moveVehicleStep()
                delay(1000)
            }
        }
    }

    private fun moveVehicleStep() {
        if (currentIndex >= routePoints.size) {
            simulationRunning = false
                runOnUiThread {
                    Toast.makeText(this, "Simulation Completed", Toast.LENGTH_SHORT).show()
                }

            return
        }

        val nextPoint = routePoints[currentIndex]
        vehicleMarker.position = nextPoint
        map.invalidate()

        checkFenceStatus(nextPoint)

        currentIndex++
    }
    private fun checkFenceStatus(point: GeoPoint) {
        val inside = isPointInsidePolygon(point,geoPoints)
//        val inside = polygon.contains(point)

        if (inside && !isInsideFence) {
            isInsideFence = true
            runOnUiThread {
                Toast.makeText(this, "Vehicle Entered Geofence", Toast.LENGTH_LONG).show()
            }

        }
        else if (!inside && isInsideFence) {
            isInsideFence = false
            runOnUiThread {
                Toast.makeText(this, "Vehicle Exited Geofence", Toast.LENGTH_LONG).show()
            }

        }
    }
    fun isPointInsidePolygon(point: GeoPoint, polygon: List<GeoPoint>): Boolean {
        var intersectCount = 0
        val size = polygon.size

        for (i in 0 until size) {
            val p1 = polygon[i]
            val p2 = polygon[(i + 1) % size]

            val lat = point.latitude
            val lon = point.longitude

            val lat1 = p1.latitude
            val lon1 = p1.longitude
            val lat2 = p2.latitude
            val lon2 = p2.longitude

            // Check if the ray intersects the edge
            val cond1 = (lon1 > lon) != (lon2 > lon)
            val slope = (lat2 - lat1) * (lon - lon1) / (lon2 - lon1 + 0.00000001) + lat1

            if (cond1 && lat < slope)
                intersectCount++
        }
        return (intersectCount % 2 == 1)
    }


}