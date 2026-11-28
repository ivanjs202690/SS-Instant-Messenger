
package com.ssinstantmessenger.networking

import android.content.Context
import org.webrtc.DataChannel
import org.webrtc.IceCandidate
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription

class WebRtcEngine(context: Context) {

    private val factory: PeerConnectionFactory

    init {
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions
                .builder(context.applicationContext)
                .createInitializationOptions()
        )

        factory = PeerConnectionFactory.builder()
            .createPeerConnectionFactory()
    }

    fun createConnection(
        onIceCandidate: (IceCandidate) -> Unit,
        onDataChannel: (DataChannel) -> Unit
    ): PeerConnection? {

        val iceServers = listOf(
            PeerConnection.IceServer.builder(
                "stun:stun.l.google.com:19302"
            ).createIceServer()
        )

        val configuration = PeerConnection.RTCConfiguration(
            iceServers
        )

        configuration.sdpSemantics =
            PeerConnection.SdpSemantics.UNIFIED_PLAN

        return factory.createPeerConnection(
            configuration,
            object : PeerConnection.Observer {

                override fun onSignalingChange(
                    state: PeerConnection.SignalingState
                ) {}

                override fun onIceConnectionChange(
                    state: PeerConnection.IceConnectionState
                ) {}

                override fun onIceConnectionReceivingChange(
                    receiving: Boolean
                ) {}

                override fun onIceGatheringChange(
                    state: PeerConnection.IceGatheringState
                ) {}

                override fun onIceCandidate(
                    candidate: IceCandidate
                ) {
                    onIceCandidate(candidate)
                }

                override fun onIceCandidatesRemoved(
                    candidates: Array<IceCandidate>
                ) {}

                override fun onAddStream(stream: MediaStream) {}

                override fun onRemoveStream(stream: MediaStream) {}

                override fun onDataChannel(channel: DataChannel) {
                    onDataChannel(channel)
                }

                override fun onRenegotiationNeeded() {}

                override fun onAddTrack(
                    receiver: RtpReceiver,
                    streams: Array<MediaStream>
                ) {}
            }
        )
    }

    fun createDataChannel(
        connection: PeerConnection,
        label: String = "ss-messenger"
    ): DataChannel {
        val options = DataChannel.Init()
        return connection.createDataChannel(label, options)
    }

    fun close() {
        factory.dispose()
    }
}
