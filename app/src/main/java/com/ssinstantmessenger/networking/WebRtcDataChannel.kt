
package com.ssinstantmessenger.networking

import org.webrtc.DataChannel
import java.nio.ByteBuffer

class WebRtcDataChannel(
    private val channel: DataChannel,
    private val onMessageReceived: (String) -> Unit,
    private val onStateChanged: (String) -> Unit
) {

    init {
        channel.registerObserver(
            object : DataChannel.Observer {

                override fun onBufferedAmountChange(
                    previousAmount: Long
                ) {}

                override fun onStateChange() {
                    onStateChanged(channel.state().name)
                }

                override fun onMessage(buffer: DataChannel.Buffer) {
                    if (buffer.binary) return

                    val bytes = ByteArray(buffer.data.remaining())
                    buffer.data.get(bytes)

                    onMessageReceived(
                        String(bytes, Charsets.UTF_8)
                    )
                }
            }
        )
    }

    fun sendMessage(message: String): Boolean {
        if (channel.state() != DataChannel.State.OPEN) {
            return false
        }

        val bytes = message.toByteArray(Charsets.UTF_8)
        val buffer = ByteBuffer.wrap(bytes)

        return channel.send(
            DataChannel.Buffer(buffer, false)
        )
    }

    fun close() {
        channel.unregisterObserver()
        channel.close()
    }
}
