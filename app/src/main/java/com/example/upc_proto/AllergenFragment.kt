package com.example.upc_proto

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch

class AllergenFragment : Fragment() {

    private val viewModel: ScannerViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_allergen_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val allergenEditText: EditText = view.findViewById(R.id.allergenEditText)
        val saveButton: Button = view.findViewById(R.id.saveButton)

        // 1. Load existing preferences from DataStore
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    // Only fill if the user hasn't typed anything yet
                    if (allergenEditText.text.isEmpty() && state.storedAllergens.isNotEmpty()) {
                        allergenEditText.setText(state.storedAllergens)
                    }
                }
            }
        }

        // 2. Save new preferences
        saveButton.setOnClickListener {
            val input = allergenEditText.text.toString().trim()
            
            // Save to persistent storage
            viewModel.setAllergens(input)
            
            Toast.makeText(requireContext(), "Preferences Saved!", Toast.LENGTH_SHORT).show()
            
            // Go back to the Start screen
            findNavController().popBackStack()
        }
    }
}
