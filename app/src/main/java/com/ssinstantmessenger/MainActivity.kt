
package com.ssinstantmessenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GothicBlack = Color(0xFF101010)
private val GothicCard = Color(0xFF1C1C1C)
private val Crimson = Color(0xFFB00020)
private val SoftWhite = Color(0xFFF2F2F2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MessengerApp()
        }
    }
}

@Composable
fun MessengerApp() {
    var selectedTab by remember { mutableStateOf("Home") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Crimson,
            background = GothicBlack,
            surface = GothicCard,
            onPrimary = SoftWhite,
            onBackground = SoftWhite,
            onSurface = SoftWhite
        )
    ) {
        Scaffold(
            containerColor = GothicBlack,
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF181818)
                ) {
                    listOf(
                        "Home", "Friends", "Chats",
                        "Groups", "Settings"
                    ).forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Text(
                                    when (tab) {
                                        "Home" -> "⌂"
                                        "Friends" -> "♙"
                                        "Chats" -> "✉"
                                        "Groups" -> "♧"
                                        else -> "⚙"
                                    }
                                )
                            },
                            label = { Text(tab) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GothicBlack)
                    .padding(padding)
                    .padding(20.dp)
            ) {
                Text(
                    "SS-INSTANT-MESSENGER",
                    color = Crimson,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(24.dp))

                when (selectedTab) {
                    "Home" -> HomeScreen()
                    "Friends" -> FriendsScreen()
                    "Chats" -> ChatsScreen()
                    "Groups" -> GroupsScreen()
                    "Settings" -> SettingsScreen()
                }
            }
        }
    }
}

@Composable
fun HomeScreen() {
    Text("Welcome", fontSize = 28.sp, fontWeight = FontWeight.Bold)
    Text("Private communication. Your way.", color = Color.LightGray)

    Spacer(Modifier.height(20.dp))

    MessengerCard("Private Messaging", "One-to-one conversations")
    MessengerCard("Group Messaging", "Talk with your groups")
    MessengerCard("Connect with Friends", "QR invitations and connection codes")
    MessengerCard("Direct Connections", "Wi-Fi and internet peer-to-peer")
}

@Composable
fun FriendsScreen() {
    Text("Friends", fontSize = 26.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    MessengerCard("Add a Friend", "QR invitations and username codes")
    MessengerCard("Friend Requests", "Incoming requests require your approval")
    MessengerCard("Your Friends", "Approved connections will appear here")
}

@Composable
fun ChatsScreen() {
    Text("Private Chats", fontSize = 26.sp, fontWeight = FontWeight.Bold)
    MessengerCard("No conversations yet", "Your private conversations will appear here")
}

@Composable
fun GroupsScreen() {
    Text("Groups", fontSize = 26.sp, fontWeight = FontWeight.Bold)
    MessengerCard("Create a Group", "Start a private group conversation")
    MessengerCard("Your Groups", "Your group conversations will appear here")
}

@Composable
fun SettingsScreen() {
    Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold)
    MessengerCard("Profile", "Manage your username and connection code")
    MessengerCard("Privacy & Security", "Security settings and friend controls")
    MessengerCard("Connections", "Wi-Fi and internet connection settings")
    MessengerCard("About", "SS-Instant-Messenger")
}

@Composable
fun MessengerCard(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = GothicCard
        )
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                title,
                color = Crimson,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(5.dp))
            Text(description, color = SoftWhite, fontSize = 14.sp)
        }
    }
}
