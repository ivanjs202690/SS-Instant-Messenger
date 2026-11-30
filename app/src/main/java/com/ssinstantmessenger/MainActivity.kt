
package com.ssinstantmessenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ssinstantmessenger.data.FriendRepository
import com.ssinstantmessenger.data.MessengerDatabase
import com.ssinstantmessenger.data.ProfileRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.first

private val GothicBlack = Color(0xFF101010)
private val GothicCard = Color(0xFF1C1C1C)
private val Crimson = Color(0xFFB00020)
private val SoftWhite = Color(0xFFF2F2F2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseAuth.getInstance().signInAnonymously()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    setContent { MessengerApp() }
                } else {
                    setContent {
                        MaterialTheme {
                            Surface {
                                Text("Sign-in failed. Please restart the app.")
                            }
                        }
                    }
                }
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
                NavigationBar(containerColor = Color(0xFF181818)) {
                    listOf("Home", "Friends", "Chats", "Groups", "Settings")
                        .forEach { tab ->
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
    val context = LocalContext.current
    val database = remember {
        MessengerDatabase.getDatabase(context)
    }
    val repository = remember {
        FriendRepository(database)
    }

    val requests by repository.getPendingRequests()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val friends by repository.getFriends()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var friendCode by remember { mutableStateOf("") }
    var addError by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }

    Text("Friends", fontSize = 26.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))

    MessengerCard("Add a Friend", "Enter a connection code") {
        friendCode = ""
        addError = ""
        showAddDialog = true
    }

    Spacer(Modifier.height(12.dp))
    Text("Friend Requests (${requests.size})", color = Crimson, fontSize = 20.sp)

    if (requests.isEmpty()) {
        Text("No incoming friend requests yet.", color = Color.LightGray)
    } else {
        requests.forEach { request ->
            MessengerCard(request.username, "Received friend request") {}

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = {
                    scope.launch {
                        repository.acceptRequest(request.requestId)
                    }
                }) {
                    Text("Accept")
                }

                TextButton(onClick = {
                    scope.launch {
                        repository.rejectRequest(request.requestId)
                    }
                }) {
                    Text("Reject")
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    Text("Your Friends (${friends.size})", color = Crimson, fontSize = 20.sp)

    if (friends.isEmpty()) {
        Text("Your approved friends will appear here.", color = Color.LightGray)
    } else {
        friends.forEach { friend ->
            MessengerCard(friend.username, "Approved friend") {
                scope.launch {
                    repository.removeFriend(friend.friendId)
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!sending) showAddDialog = false
            },
            title = { Text("Add a Friend") },
            text = {
                Column {
                    OutlinedTextField(
                        value = friendCode,
                        onValueChange = {
                            friendCode = it
                            addError = ""
                        },
                        label = { Text("Connection code") },
                        singleLine = true
                    )

                    if (addError.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(addError, color = Crimson)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !sending && friendCode.isNotBlank(),
                    onClick = {
                        sending = true
                        addError = ""

                        scope.launch {
                            try {
                                val senderUid = auth.currentUser?.uid

                                if (senderUid == null) {
                                    throw Exception("You are not signed in.")
                                }

                                val code = friendCode.trim()

                                val codeSnapshot = firestore
                                    .collection("connectionCodes")
                                    .document(code)
                                    .get()
                                    .await()

                                val targetUid = codeSnapshot
                                    .getString("uid")

                                if (targetUid.isNullOrBlank()) {
                                    throw Exception("Connection code not found.")
                                }

                                if (targetUid == senderUid) {
                                    throw Exception("You cannot add yourself.")
                                }

                                val targetSnapshot = firestore
                                    .collection("users")
                                    .document(targetUid)
                                    .get()
                                    .await()

                                val targetUsername =
                                    targetSnapshot.getString("username")
                                        ?: "Friend"

                                val profile = database
                                    .messengerDao()
                                    .getProfile()
                                    .first()

                                if (profile == null) {
                                    throw Exception(
                                        "Please create your profile first."
                                    )
                                }

                                val existingRequest = firestore
                                    .collection("friendRequests")
                                    .whereEqualTo("senderUid", senderUid)
                                    .whereEqualTo("recipientUid", targetUid)
                                    .whereEqualTo("status", "PENDING")
                                    .get()
                                    .await()

                                if (!existingRequest.isEmpty) {
                                    throw Exception(
                                        "You already sent a request."
                                    )
                                }

                                val requestId = firestore
                                    .collection("friendRequests")
                                    .document()
                                    .id

                                firestore
                                    .collection("friendRequests")
                                    .document(requestId)
                                    .set(
                                        mapOf(
                                            "requestId" to requestId,
                                            "senderUid" to senderUid,
                                            "senderUsername" to profile.username,
                                            "recipientUid" to targetUid,
                                            "recipientUsername" to targetUsername,
                                            "status" to "PENDING",
                                            "createdAt" to System.currentTimeMillis()
                                        )
                                    )
                                    .await()

                                showAddDialog = false
                                friendCode = ""
                            } catch (e: Exception) {
                                addError = e.message
                                    ?: "Unable to send friend request."
                            } finally {
                                sending = false
                            }
                        }
                    }
                ) {
                    Text(if (sending) "Sending..." else "Send Request")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !sending,
                    onClick = { showAddDialog = false }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = GothicCard,
            titleContentColor = Crimson,
            textContentColor = SoftWhite
        )
    }
}

@Composable
fun ChatsScreen() {
    Text("Private Chats", fontSize = 26.sp, fontWeight = FontWeight.Bold)
    MessengerCard("No conversations yet", "Your private conversations will appear here")
}

@Composable
fun GroupsScreen() {
    var showDialog by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }

    Text("Groups", fontSize = 26.sp, fontWeight = FontWeight.Bold)

    MessengerCard("Create a Group", "Start a private group conversation") {
        showDialog = true
    }

    MessengerCard("Your Groups", "Your group conversations will appear here")

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Create a Group") },
            text = {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Group name") }
                )
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Close")
                }
            },
            containerColor = GothicCard
        )
    }
}

@Composable
fun SettingsScreen() {
    var showProfile by remember { mutableStateOf(false) }

    Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold)

    MessengerCard("Profile", "Manage your username and connection code") {
        showProfile = true
    }

    MessengerCard("Privacy & Security", "Security settings and friend controls")
    MessengerCard("Connections", "Wi-Fi and internet connection settings")
    MessengerCard("About", "SS-Instant-Messenger")

    if (showProfile) {
        ProfileScreen(onClose = { showProfile = false })
    }
}

@Composable
fun ProfileScreen(onClose: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    val database = remember {
        MessengerDatabase.getDatabase(context)
    }

    val repository = remember {
        ProfileRepository(database.messengerDao())
    }

    val profile by repository.getProfile()
        .collectAsStateWithLifecycle(initialValue = null)

    var username by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Your Profile") },
        text = {
            Column {
                if (profile == null) {
                    Text("Create your local messenger profile.")
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Choose a username") },
                        singleLine = true
                    )

                    if (error.isNotBlank()) {
                        Text(error, color = Crimson)
                    }
                } else {
                    Text("Username", color = Crimson)
                    Text(profile!!.username, fontSize = 18.sp)

                    Spacer(Modifier.height(12.dp))
                    Text("Connection Code", color = Crimson)

                    Text(
                        profile!!.connectionCode,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))
                    Text("Share this code with people you want to connect with.")

                    Spacer(Modifier.height(10.dp))

                    TextButton(
                        onClick = {
                            val inviteText =
                                "Join me on SS-Instant-Messenger! My connection code is ${profile!!.connectionCode}."

                            val shareIntent = android.content.Intent(
                                android.content.Intent.ACTION_SEND
                            ).apply {
                                type = "text/plain"
                                putExtra(
                                    android.content.Intent.EXTRA_TEXT,
                                    inviteText
                                )
                            }

                            context.startActivity(
                                android.content.Intent.createChooser(
                                    shareIntent,
                                    "Share your connection code"
                                )
                            )
                        }
                    ) {
                        Text("Share Connection Code")
                    }
                }
            }
        },
        confirmButton = {
            if (profile == null) {
                TextButton(
                    enabled = !saving,
                    onClick = {
                        if (username.isBlank()) {
                            error = "Please enter a username."
                        } else {
                            saving = true
                            error = ""

                            scope.launch {
                                try {
                                    val newProfile =
                                        repository.createProfile(username)

                                    if (newProfile == null) {
                                        error = "Unable to create profile."
                                    } else {
                                        val uid =
                                            auth.currentUser?.uid

                                        if (uid == null) {
                                            error = "Authentication unavailable."
                                        } else {
                                            val userRef =
                                                firestore.collection("users")
                                                    .document(uid)

                                            val codeRef =
                                                firestore.collection("connectionCodes")
                                                    .document(newProfile.connectionCode)

                                            val batch = firestore.batch()

                                            batch.set(
                                                userRef,
                                                mapOf(
                                                    "username" to newProfile.username,
                                                    "connectionCode" to newProfile.connectionCode,
                                                    "uid" to uid
                                                )
                                            )

                                            batch.set(
                                                codeRef,
                                                mapOf("uid" to uid)
                                            )

                                            batch.commit().await()
                                        }
                                    }
                                } catch (e: Exception) {
                                    error = e.message
                                        ?: "Profile saving failed."
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                ) {
                    Text(if (saving) "Saving..." else "Create Profile")
                }
            } else {
                TextButton(onClick = onClose) {
                    Text("Close")
                }
            }
        },
        dismissButton = {
            if (profile == null) {
                TextButton(onClick = onClose) {
                    Text("Cancel")
                }
            }
        },
        containerColor = GothicCard,
        titleContentColor = Crimson,
        textContentColor = SoftWhite
    )
}

@Composable
fun MessengerCard(
    title: String,
    description: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clickable { onClick() },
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
