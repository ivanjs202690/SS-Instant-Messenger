
package com.ssinstantmessenger.networking

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket

class LocalTcpTransport(
    private val onMessageReceived: (String, String) -> Unit,
    private val onError: (String) -> Unit
) {
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private var serverSocket: ServerSocket? = null

    fun startServer(port: Int = 45872) {
        scope.launch {
            try {
                val server = ServerSocket(port)
                serverSocket = server

                while (!server.isClosed) {
                    val client = server.accept()

                    launch {
                        handleClient(client)
                    }
                }
            } catch (error: Exception) {
                if (serverSocket?.isClosed != true) {
                    onError(error.message ?: "Server error")
                }
            }
        }
    }

    private fun handleClient(socket: Socket) {
        socket.use { client ->
            try {
                client.soTimeout = 15000

                val input = DataInputStream(
                    client.getInputStream()
                )

                val message = input.readUTF()
                val sender = client.inetAddress.hostAddress ?: "Unknown"

                onMessageReceived(sender, message)
            } catch (error: Exception) {
                onError(error.message ?: "Message receive error")
            }
        }
    }

    suspend fun sendMessage(
        address: String,
        port: Int,
        message: String
    ): Boolean {
        return kotlinx.coroutines.withContext(Dispatchers.IO) {
            try {
                Socket().use { socket ->
                    socket.connect(
                        InetSocketAddress(address, port),
                        5000
                    )
                    socket.soTimeout = 10000

                    val output = DataOutputStream(
                        socket.getOutputStream()
                    )

                    output.writeUTF(message)
                    output.flush()
                }

                true
            } catch (error: Exception) {
                onError(error.message ?: "Message send failed")
                false
            }
        }
    }

    fun stop() {
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }

        serverSocket = null
        scope.cancel()
    }
}
