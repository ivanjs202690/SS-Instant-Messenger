# SS-Instant-Messenger
SS-Instant-Messenger

Private communication. No central messaging database.

SS-Instant-Messenger is an Android messaging application project built with Kotlin.

Features

- Private one-to-one messaging
- Group messaging
- Wi-Fi peer-to-peer connections
- Internet peer-to-peer connections
- QR code friend invitations
- Username and connection codes
- Mandatory friend approval
- Encrypted messaging (planned)
- Local message storage
- Dark gothic black and crimson interface

Technology

- Kotlin
- Jetpack Compose
- Android SDK
- Room Database
- Gradle Kotlin DSL
- WebRTC DataChannels (planned)

Architecture

Designed around direct device-to-device communication without a central messaging database or backend.

Internet connections may be limited by NAT and firewall restrictions. No relay server or central push notification service is planned.

Project Status

Early development.

The initial Android interface has been drafted. Networking, encryption, friend management, and messaging are still being developed.

Android

- Package: "com.ssinstantmessenger"
- Minimum Android version: 8.0 (planned)

Security Notice

This project is not yet ready for sensitive communications. Security features require implementation, testing, and review.

License

To be determined.

---

SS-Instant-Messenger — Private communication, your way.
