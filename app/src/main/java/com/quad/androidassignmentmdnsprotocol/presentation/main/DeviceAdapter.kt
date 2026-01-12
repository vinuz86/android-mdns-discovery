package com.quad.androidassignmentmdnsprotocol.presentation.main

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.quad.androidassignmentmdnsprotocol.R
import com.quad.androidassignmentmdnsprotocol.data.local.DeviceEntity

class DeviceAdapter(
    private val onClick: (DeviceEntity) -> Unit
) : RecyclerView.Adapter<DeviceAdapter.VH>() {

    private val items = mutableListOf<DeviceEntity>()

    fun submit(list: List<DeviceEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(p: ViewGroup, v: Int): VH {
        val view = LayoutInflater.from(p.context)
            .inflate(R.layout.item_device, p, false)
        return VH(view, onClick)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, i: Int) = h.bind(items[i])

    class VH(view: View,
             private val onClick: (DeviceEntity) -> Unit) : RecyclerView.ViewHolder(view) {
        fun bind(d: DeviceEntity) {
            itemView.findViewById<TextView>(R.id.tvName).text = d.deviceName
            itemView.findViewById<TextView>(R.id.tvIp).text = d.ipAddress
            val status: TextView?
            status = itemView.findViewById(R.id.tvStatus)

            if (d.isOnline) {
                    status.setText("ONLINE")
                    status.setTextColor(Color.parseColor("#2E7D32"))// green
                } else {
                    status.setText("OFFLINE")
                    status.setTextColor(Color.parseColor("#C62828")) // red
                }
            itemView.setOnClickListener { onClick(d) }

        }
    }
}