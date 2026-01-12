package com.quad.androidassignmentmdnsprotocol.presentation.detail

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.quad.androidassignmentmdnsprotocol.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailActivity : AppCompatActivity() {

    private val vm: DetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val tvIp = findViewById<TextView>(R.id.tvPublicIp)
        val tvLoc = findViewById<TextView>(R.id.tvLocation)
        val tvComp = findViewById<TextView>(R.id.tvCompany)
        val tvCarrier = findViewById<TextView>(R.id.tvCarrier)
        val progress = findViewById<ProgressBar>(R.id.progress)

        vm.loading.observe(this) {
            progress.visibility = if (it) View.VISIBLE else View.GONE
        }

        vm.data.observe(this) {
            tvIp.text = "Public IP: ${it.optString("ip")}"
            tvLoc.text = "Location: ${it.optString("city")}, ${it.optString("region")}, ${it.optString("country")}"
            tvComp.text = "Company: ${it.optString("org")}"
            tvCarrier.text = "Carrier: ${it.optString("org")}"
        }

        vm.loadIpInfo()
    }
}