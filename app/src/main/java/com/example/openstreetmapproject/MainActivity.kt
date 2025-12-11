package com.example.openstreetmapproject

import android.Manifest
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {
     lateinit var btn1: Button
     lateinit var btn2: Button
     lateinit var btn3: Button
     lateinit var btn4: Button
     lateinit var btn5: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        initcomponent()
        requestUserPermissions()
    }
    fun initcomponent()
    {
        btn1 = findViewById<Button>(R.id.btn1)
        btn2 = findViewById<Button>(R.id.btn2)
        btn3 = findViewById<Button>(R.id.btn3)
        btn4 = findViewById<Button>(R.id.btn4)
        btn5 = findViewById<Button>(R.id.btn5)
        
        btn1.setOnClickListener {
            val intent:Intent = Intent(this, SimpleLocActivity::class.java)
            startActivity(intent)
        }
        btn2.setOnClickListener {
            val intent:Intent = Intent(this, LastKnownLocation::class.java)
            startActivity(intent) }
        btn3.setOnClickListener { val intent:Intent = Intent(this, CurrentLocation::class.java)
            startActivity(intent) }
        btn4.setOnClickListener {
            val intent:Intent = Intent(this, PolyLineOnMap::class.java)
            startActivity(intent)
        }
        btn5.setOnClickListener {
            val intent:Intent = Intent(this, TrackingDemo::class.java)
            startActivity(intent)
        }
    }
    private fun requestUserPermissions() {
        val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if(ActivityCompat.checkSelfPermission(this@MainActivity, permissions[0]) != PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this@MainActivity, permissions[1]) != PackageManager.PERMISSION_GRANTED)
        {
            ActivityCompat.requestPermissions(this, permissions, 100)
        }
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
                Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show()
            }
            else{
                Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show()
            }
        }
    }
}