package com.dheeraj.ustassignment.repository

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log
import com.dheeraj.ustassignment.data.AppDatabase
import com.dheeraj.ustassignment.data.DeviceEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DeviceRepository(context: Context) {

    private val db = AppDatabase.get(context)
    private val dao = db.deviceDao()

    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val ioScope = CoroutineScope(Dispatchers.IO)

    private val serviceType = "_http._tcp." // or a more specific service for your devices[web:16]

    val devicesFlow = dao.observeDevices()

    fun startDiscovery() {
        ioScope.launch { dao.markAllOffline() }

        nsdManager.discoverServices(
            serviceType,
            NsdManager.PROTOCOL_DNS_SD,
            discoveryListener
        )
    }

    fun stopDiscovery() {
        try {
            nsdManager.stopServiceDiscovery(discoveryListener)
        } catch (_: Exception) {
        }
    }

    private val discoveryListener = object : NsdManager.DiscoveryListener {
        override fun onDiscoveryStarted(regType: String) {
            Log.e("TAG", "discovery started "+regType)

        }

        override fun onServiceFound(serviceInfo: NsdServiceInfo) {
            if (!serviceInfo.serviceType.contains(serviceType)) return

            nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                override fun onResolveFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
                    Log.e("TAG", "onResolveFailed "+errorCode)

                }

                override fun onServiceResolved(resolvedInfo: NsdServiceInfo) {
                    val host = resolvedInfo.host?.hostAddress ?: return
                    val name = resolvedInfo.serviceName ?: host
                    ioScope.launch {
                        val device = DeviceEntity(
                            ip = host,
                            name = name,
                            lastSeenTimestamp = System.currentTimeMillis(),
                            isOnline = true
                        )
                        dao.upsert(device)
                    }
                }
            })
        }

        override fun onServiceLost(serviceInfo: NsdServiceInfo) {
            // optional: could mark offline by IP if needed

            Log.e("TAG", "onServiceLost "+serviceInfo.serviceName)
        }

        override fun onDiscoveryStopped(serviceType: String) {}
        override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
            nsdManager.stopServiceDiscovery(this)
        }

        override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
            nsdManager.stopServiceDiscovery(this)
        }
    }
}