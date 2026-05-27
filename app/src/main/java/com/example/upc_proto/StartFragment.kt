package com.example.upc_proto

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class StartFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_start, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ensure status bar icons are DARK for the start screen so they are visible on our light background
        val window = requireActivity().window
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        // Find buttons in the fragment_start layout
        val scanNowButton: Button = view.findViewById(R.id.scanNowButton)
        val allergenButton: Button = view.findViewById(R.id.allergenButton)

        // Use NavController to move to the Scanner screen
        scanNowButton.setOnClickListener {
            findNavController().navigate(R.id.action_startFragment_to_scannerFragment)
        }

        // Navigate to the Allergen Settings screen
        allergenButton.setOnClickListener {
            findNavController().navigate(R.id.action_startFragment_to_allergenFragment)
        }
    }
}
