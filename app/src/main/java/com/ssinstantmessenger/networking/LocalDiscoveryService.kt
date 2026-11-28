
package com.ssinstantmessenger.networking

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo

class LocalDiscoveryService(
    context: Context,
    private val onDeviceFound: (String, String, Int) -> Unit,
    private val onDeviceLost: (String) -> Unit
) {
    private val nsdManager =
        context.getSystemService(Context.NSD_SERVICE) as NsdManager

    private val serviceType = "_ssim._tcp."
    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null

    fun start(username: String, port: Int) {
        stop()

        val serviceInfo = NsdServiceInfo().apply {
            serviceName = "SSIM-$username"
            serviceType = this@LocalDiscoveryService.serviceType
            setPort(port)
        }

        val registerListener =
            object : NsdManager.RegistrationListener {
                override fun onServiceRegistered(
                    serviceInfo: NsdServiceInfo
                ) = Unit

                override fun onRegistrationFailed(
                    serviceInfo: NsdServiceInfo,
                    errorCode: Int
                ) = Unit

                override fun onServiceUnregistered(
                    serviceInfo: NsdServiceInfo
                ) = Unit

                override fun onUnregistrationFailed(
                    serviceInfo: NsdServiceInfo,
                    errorCode: Int
                ) = Unit
            }

        registrationListener = registerListener

        nsdManager.registerService(
            serviceInfo,
            NsdManager.PROTOCOL_DNS_SD,
            registerListener
        )

        val listener =
            object : NsdManager.DiscoveryListener {
                override fun onDiscoveryStarted(serviceType: String) = Unit

                override fun onServiceFound(service: NsdServiceInfo) {
                    if (service.serviceType == serviceType ||
                        service.serviceType.trimEnd('.') ==
                        serviceType.trimEnd('.')
                    ) {
                        nsdManager.resolveService(
                            service,
                            object : NsdManager.ResolveListener {
                                override fun onResolveFailed(
                                    serviceInfo: NsdServiceInfo,
                                    errorCode: Int
                                ) = Unit

                                override fun onServiceResolved(
                                    serviceInfo: NsdServiceInfo
                                ) {
                                    val host = serviceInfo.host
                                        ?.hostAddress ?: return

                                    onDeviceFound(
                                        serviceInfo.serviceName,
                                        host,
                                        serviceInfo.port
                                    )
                                }
                            }
                        )
                    }
                }

                override fun onServiceLost(service: NsdServiceInfo) {
                    onDeviceLost(service.serviceName)
                }

                override fun onDiscoveryStopped(serviceType: String) = Unit

                override fun onStartDiscoveryFailed(
                    serviceType: String,
                    errorCode: Int
                ) {
                    try {
                        nsdManager.stopServiceDiscovery(this)
                    } catch (_: Exception) {
                    }
                }

                override fun onStopDiscoveryFailed(
                    serviceType: String,
                    errorCode: Int
                ) = Unit
            }

        discoveryListener = listener

        nsdManager.discoverServices(
            serviceType,
            NsdManager.PROTOCOL_DNS_SD,
            listener
        )
    }

    fun stop() {
        discoveryListener?.let {
            try {
                nsdManager.stopServiceDiscovery(it)
            } catch (_: Exception) {
            }
        }
        discoveryListener = null

        registrationListener?.let {
            try {
                nsdManager.unregisterService(it)
            } catch (_: Exception) {
            }
        }
        registrationListener = null
    }
}
