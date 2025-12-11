package com.dheeraj.ustassignment.ui.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.dheeraj.ustassignment.R
import com.dheeraj.ustassignment.data.DeviceEntity
import com.dheeraj.ustassignment.databinding.FragmentDevicesListBinding
import com.dheeraj.ustassignment.repository.DeviceRepository
import com.dheeraj.ustassignment.ui.adapters.DeviceAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * A fragment representing a list of Items.
 */
class DevicesFragment : Fragment() {


    private var _binding: FragmentDevicesListBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: DeviceRepository
    private val adapter = DeviceAdapter(::onDeviceClicked)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = DeviceRepository(requireContext())

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDevicesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvDevices.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDevices.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repository.devicesFlow.collectLatest { devices ->
                adapter.submitList(devices)
            }
        }
    }

    private fun onDeviceClicked(device: DeviceEntity) {
        val action = DevicesFragmentDirections
            .actionDevicesFragmentToDeviceDetails(
                deviceIp = device.ip,
                deviceName = device.name
            )
        findNavController().navigate(action)
    }

    override fun onStart() {
        super.onStart()
        binding.progressDiscovery.visibility = View.VISIBLE
        repository.startDiscovery()
    }

    override fun onStop() {
        super.onStop()
        binding.progressDiscovery.visibility = View.GONE
        repository.stopDiscovery()
    }

}