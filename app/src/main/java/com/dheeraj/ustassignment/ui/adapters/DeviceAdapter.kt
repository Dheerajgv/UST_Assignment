package com.dheeraj.ustassignment.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dheeraj.ustassignment.data.DeviceEntity
import com.dheeraj.ustassignment.databinding.FragmentDevicesItemBinding

class DeviceAdapter(
    private val onClick: (DeviceEntity) -> Unit
) : RecyclerView.Adapter<DeviceAdapter.VH>() {

    private val items = mutableListOf<DeviceEntity>()

    fun submitList(newItems: List<DeviceEntity>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class VH(val binding: FragmentDevicesItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(device: DeviceEntity) {
            binding.tvDeviceName.text = device.name
            binding.tvDeviceIp.text = device.ip
            binding.tvStatus.text = if (device.isOnline) "Online" else "Offline"
            binding.root.setOnClickListener { onClick(device) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = FragmentDevicesItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
