package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ThemeMode
import com.example.ui.navigation.ScreenRecorderAppNav
import com.example.ui.theme.ScreenRecorderProTheme
import com.example.ui.viewmodel.RecorderViewModel
import com.example.ui.viewmodel.RecordingsViewModel
import com.example.ui.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {

    private val recorderViewModel: RecorderViewModel by viewModels()
    private val recordingsViewModel: RecordingsViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    private lateinit var mediaProjectionLauncher: ActivityResultLauncher<Intent>
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Register MediaProjection result launcher
        mediaProjectionLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                recorderViewModel.startServiceRecording(result.resultCode, result.data)
            } else {
                Toast.makeText(this, "Screen capture permission was cancelled", Toast.LENGTH_SHORT).show()
            }
        }

        // Register runtime permissions launcher
        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val audioGranted = permissions[Manifest.permission.RECORD_AUDIO] ?: true
            if (!audioGranted) {
                recorderViewModel.showPermissionExplanation(true)
            } else {
                launchScreenCaptureIntent()
            }
        }

        setContent {
            val settings = settingsViewModel.settings.collectAsStateWithLifecycle()

            ScreenRecorderProTheme(
                themeMode = settings.value.themeMode,
                dynamicColor = false
            ) {
                ScreenRecorderAppNav(
                    recorderViewModel = recorderViewModel,
                    recordingsViewModel = recordingsViewModel,
                    settingsViewModel = settingsViewModel,
                    onLaunchMediaProjection = {
                        checkPermissionsAndRecord()
                    }
                )
            }
        }
    }

    private fun checkPermissionsAndRecord() {
        val permissionsToRequest = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.RECORD_AUDIO)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        } else {
            launchScreenCaptureIntent()
        }
    }

    private fun launchScreenCaptureIntent() {
        val mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val captureIntent = mediaProjectionManager.createScreenCaptureIntent()
        mediaProjectionLauncher.launch(captureIntent)
    }
}
