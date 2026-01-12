package com.quad.androidassignmentmdnsprotocol.presentation.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.quad.androidassignmentmdnsprotocol.R
import com.quad.androidassignmentmdnsprotocol.presentation.detail.DetailActivity
import com.quad.androidassignmentmdnsprotocol.presentation.login.LoginActivity
import com.quad.androidassignmentmdnsprotocol.presentation.login.LoginViewModel
import com.quad.androidassignmentmdnsprotocol.utils.NetworkChecker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter : DeviceAdapter
    @Inject
    lateinit var networkChecker: NetworkChecker

    // Runtime permission launcher (Android 13+)
    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                viewModel.loadDevices()
            } else {
                showPermissionDenied()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        observeLogout()
        observeNetwork()

        setupRecyclerView()
        observeViewModel()

        if (hasNearbyWifiPermission()) {
            viewModel.loadDevices()
        } else {
            requestNearbyPermission()
        }

    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.recycler)

        adapter = DeviceAdapter { device ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("ip", device.ipAddress)
            intent.putExtra("name", device.deviceName)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        val loadingLayout = findViewById<View>(R.id.loadingLayout)
        val recyclerView = findViewById<RecyclerView>(R.id.recycler)

        viewModel.loading.observe(this) { isLoading ->
            loadingLayout.visibility = if (isLoading) View.VISIBLE else View.GONE
            recyclerView.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.devices.observe(this) { devices ->
            adapter.submit(devices)
        }
    }


    private fun hasNearbyWifiPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.NEARBY_WIFI_DEVICES
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }


    private fun requestNearbyPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(
                Manifest.permission.NEARBY_WIFI_DEVICES
            )
        }
    }

    private fun showPermissionDenied() {
        Toast.makeText(
            this,
            "Nearby Wi-Fi permission is required to discover devices",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun observeNetwork() {
        //detect network loss
        if(!networkChecker.isAvailable()) {
            Toast.makeText(
                this,
                "Network unavailable. Logging out.",
                Toast.LENGTH_LONG
            ).show()

            suspend {
                delay(2000)
            }

            viewModel.logoutDueToNetwork()
        }
    }

    private fun observeLogout() {
        viewModel.logoutEvent.observe(this) {
            navigateToLogin()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}