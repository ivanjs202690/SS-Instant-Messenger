
package com.ssinstantmessenger.networking

import org.webrtc.IceCandidate
import org.webrtc.PeerConnection
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription

class WebRtcSignaling {

    fun createOffer(
        connection: PeerConnection,
        onCreated: (SessionDescription?) -> Unit
    ) {
        connection.createOffer(
            object : SdpObserver {
                override fun onCreateSuccess(
                    description: SessionDescription
                ) {
                    connection.setLocalDescription(
                        object : SdpObserver {
                            override fun onSetSuccess() {
                                onCreated(description)
                            }

                            override fun onSetFailure(error: String) {
                                onCreated(null)
                            }

                            override fun onCreateSuccess(
                                description: SessionDescription
                            ) {}

                            override fun onCreateFailure(error: String) {}
                        },
                        description
                    )
                }

                override fun onCreateFailure(error: String) {
                    onCreated(null)
                }

                override fun onSetSuccess() {}
                override fun onSetFailure(error: String) {}
            },
            org.webrtc.MediaConstraints()
        )
    }

    fun createAnswer(
        connection: PeerConnection,
        onCreated: (SessionDescription?) -> Unit
    ) {
        connection.createAnswer(
            object : SdpObserver {
                override fun onCreateSuccess(
                    description: SessionDescription
                ) {
                    connection.setLocalDescription(
                        object : SdpObserver {
                            override fun onSetSuccess() {
                                onCreated(description)
                            }

                            override fun onSetFailure(error: String) {
                                onCreated(null)
                            }

                            override fun onCreateSuccess(
                                description: SessionDescription
                            ) {}

                            override fun onCreateFailure(error: String) {}
                        },
                        description
                    )
                }

                override fun onCreateFailure(error: String) {
                    onCreated(null)
                }

                override fun onSetSuccess() {}
                override fun onSetFailure(error: String) {}
            },
            org.webrtc.MediaConstraints()
        )
    }

    fun setRemoteDescription(
        connection: PeerConnection,
        description: SessionDescription,
        onComplete: (Boolean) -> Unit
    ) {
        connection.setRemoteDescription(
            object : SdpObserver {
                override fun onSetSuccess() {
                    onComplete(true)
                }

                override fun onSetFailure(error: String) {
                    onComplete(false)
                }

                override fun onCreateSuccess(
                    description: SessionDescription
                ) {}

                override fun onCreateFailure(error: String) {}
            },
            description
        )
    }

    fun addRemoteCandidate(
        connection: PeerConnection,
        candidate: IceCandidate
    ): Boolean {
        return connection.addIceCandidate(candidate)
    }
}
