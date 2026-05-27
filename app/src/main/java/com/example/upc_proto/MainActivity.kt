package com.example.upc_proto

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // This allows the fragment background to fill the entire screen
        enableEdgeToEdge()
        
        setContentView(R.layout.activity_main)
    }
}
