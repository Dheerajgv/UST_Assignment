package com.dheeraj.ustassignment.ui.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.dheeraj.ustassignment.api.HttpClient
import com.dheeraj.ustassignment.databinding.FragmentDeviceDetailsBinding
import kotlinx.coroutines.launch
import org.json.JSONObject

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val deviceIp = "device_ip"
private const val deviceName = "device_name"

/**
 * A simple [Fragment] subclass.
 * Use the [DeviceDetail.newInstance] factory method to
 * create an instance of this fragment.
 */
class DeviceDetail : Fragment() {


    private var _binding: FragmentDeviceDetailsBinding? = null
    private val binding get() = _binding!!


    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(deviceIp)
            param2 = it.getString(deviceName)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentDeviceDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvDeviceHeader.text =
            "Device: $param2 (${param1})"

        viewLifecycleOwner.lifecycleScope.launch {
            loadPublicIpInfo()
        }
    }
    private suspend fun loadPublicIpInfo() {
        try {
            val ipResponse = HttpClient.get("https://api.ipify.org?format=json") // ipify[web:22]
            val ipJson = JSONObject(ipResponse)
            val publicIp = ipJson.getString("ip")
            binding.tvPublicIp.text = "Public IP: $publicIp"

            val infoResponse = HttpClient.get("https://ipinfo.io/$publicIp/geo") // ipinfo[web:31]
            val infoJson = JSONObject(infoResponse)

            val city = infoJson.optString("city")
            val region = infoJson.optString("region")
            val country = infoJson.optString("country")
            val loc = infoJson.optString("loc")
            val postal = infoJson.optString("postal")
            val org = infoJson.optString("org")
            val carrier = infoJson.optString("carrier")

            binding.tvGeoInfo.text =
                "Location: $city, $region, $country\nCoords: $loc\nPostal: $postal"
            binding.tvOrg.text = "Organization: $org"
            binding.tvCarrier.text = "Carrier: $carrier"
        } catch (e: Exception) {
            binding.tvPublicIp.text = "Failed to load IP info: ${e.message}"
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}