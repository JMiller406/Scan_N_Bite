package com.example.upc_proto

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

class ScannerFragment : Fragment() {

    // 1. Initialize the 'Waiter' (ViewModel)
    private val viewModel: ScannerViewModel by viewModels()

    private lateinit var cameraController: LifecycleCameraController

    // Permission launcher for Fragment
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(requireContext(), getString(R.string.camera_permission_required), Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for the scanner screen
        return inflater.inflate(R.layout.fragment_scanner, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ensure status bar icons are LIGHT for the camera screen
        val window = requireActivity().window
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        // --- Milestone 3: Observe the UiState for Allergen Warnings ---
        val resultCard: MaterialCardView = view.findViewById(R.id.resultCard)
        val barcodeText: TextView = view.findViewById(R.id.barcodeText)
        val productNameText: TextView = view.findViewById(R.id.productNameText)
        val nutriScoreIcon: ImageView = view.findViewById(R.id.nutriScoreIcon)
        val allergenWarningText: TextView = view.findViewById(R.id.allergenWarningText)
        val matchedAllergenText: TextView = view.findViewById(R.id.matchedAllergenText)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    // Update UI with the latest state
                    barcodeText.text = state.scannedBarcode.ifEmpty { getString(R.string.barcode_placeholder) }
                    productNameText.text = state.productName.ifEmpty { getString(R.string.product_waiting) }
                    updateNutriScoreIcon(state.nutriScore, nutriScoreIcon)

                    // React to allergen detection
                    if (state.isAllergenFound) {
                        resultCard.setCardBackgroundColor(Color.parseColor("#FFEBEE")) // Light Red
                        allergenWarningText.visibility = View.VISIBLE
                        
                        // Show the specific ingredient that matched using strings.xml
                        matchedAllergenText.visibility = View.VISIBLE
                        matchedAllergenText.text = getString(R.string.contains_format, state.matchedAllergen.uppercase())
                        
                        productNameText.setTextColor(Color.RED)
                    } else {
                        resultCard.setCardBackgroundColor(Color.WHITE)
                        allergenWarningText.visibility = View.GONE
                        matchedAllergenText.visibility = View.GONE
                        productNameText.setTextColor(ContextCompat.getColor(requireContext(), R.color.purple_500))
                    }
                }
            }
        }

        // Check permissions when the view is created
        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val view = requireView()
        val statusText: TextView = view.findViewById(R.id.statusText)
        val previewView: PreviewView = view.findViewById(R.id.previewView)
        val rescanButton: Button = view.findViewById(R.id.rescanButton)

        // Rescan logic
        rescanButton.setOnClickListener {
            viewModel.reset()
            statusText.text = getString(R.string.status_ready)
            statusText.visibility = View.VISIBLE
        }

        cameraController = LifecycleCameraController(requireContext())
        cameraController.setImageAnalysisAnalyzer(
            Executors.newSingleThreadExecutor(),
            BarcodeScanner { result ->
                activity?.runOnUiThread {
                    statusText.text = getString(R.string.status_fetching)
                    statusText.visibility = View.VISIBLE
                }

                viewModel.onBarcodeDetected(result) {
                    activity?.runOnUiThread {
                        statusText.visibility = View.GONE
                    }
                }
            }
        )

        // Bind the camera to the Fragment's lifecycle
        cameraController.bindToLifecycle(viewLifecycleOwner)
        previewView.controller = cameraController
    }

    private fun updateNutriScoreIcon(grade: String, icon: ImageView) {
        if (grade.isEmpty()) {
            icon.visibility = View.GONE
            return
        }

        icon.visibility = View.VISIBLE
        when (grade.lowercase()) {
            "a", "b" -> icon.setImageResource(R.drawable.ic_score_good)
            "c" -> icon.setImageResource(R.drawable.ic_score_ok)
            "d", "e" -> icon.setImageResource(R.drawable.ic_score_bad)
            else -> icon.visibility = View.GONE
        }
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
}
