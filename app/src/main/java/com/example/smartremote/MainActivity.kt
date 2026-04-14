package com.example.smartremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFF27D26),
                    background = Color(0xFF121212),
                    surface = Color(0xFF1E1E1E)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RemoteScreen()
                }
            }
        }
    }
}

@Composable
fun RemoteScreen(viewModel: RemoteViewModel = viewModel()) {
    var activeTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Status Bar Space
        Spacer(modifier = Modifier.height(32.dp))

        // Content
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                0 -> RemoteControlTab(viewModel)
                1 -> AppLauncherTab(viewModel)
                2 -> CastingTab(viewModel)
                3 -> SettingsTab(viewModel)
            }
        }

        // Bottom Navigation
        NavigationBar(
            containerColor = Color(0xFF1E1E1E).copy(alpha = 0.8f),
            modifier = Modifier.clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
        ) {
            NavigationBarItem(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                icon = { Icon(Icons.Default.Tv, contentDescription = "Remote") },
                label = { Text("Remote", fontSize = 10.sp) }
            )
            NavigationBarItem(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                icon = { Icon(Icons.Default.Apps, contentDescription = "Apps") },
                label = { Text("Apps", fontSize = 10.sp) }
            )
            NavigationBarItem(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                icon = { Icon(Icons.Default.Cast, contentDescription = "Cast") },
                label = { Text("Cast", fontSize = 10.sp) }
            )
            NavigationBarItem(
                selected = activeTab == 3,
                onClick = { activeTab = 3 },
                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                label = { Text("Settings", fontSize = 10.sp) }
            )
        }
    }
}

@Composable
fun RemoteControlTab(viewModel: RemoteViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.togglePower() },
                modifier = Modifier.size(56.dp).background(
                    if (viewModel.isPowerOn) Color(0xFFEF4444).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                    CircleShape
                )
            ) {
                Icon(Icons.Default.PowerSettingsNew, contentDescription = "Power", tint = if (viewModel.isPowerOn) Color(0xFFEF4444) else Color.White.copy(alpha = 0.4f))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Connected to", color = Color(0xFF8E9299), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(viewModel.tvName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            IconButton(
                onClick = { },
                modifier = Modifier.size(56.dp).background(Color.White.copy(alpha = 0.05f), CircleShape)
            ) {
                Icon(Icons.Default.Cast, contentDescription = "Cast", tint = Color.White.copy(alpha = 0.6f))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Mode Switcher
        Row(
            modifier = Modifier.background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)).padding(4.dp)
        ) {
            Button(
                onClick = { viewModel.setTouchpadMode(false) },
                colors = ButtonDefaults.buttonColors(containerColor = if (!viewModel.isTouchpadMode) Color(0xFFF27D26) else Color.Transparent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("D-Pad")
            }
            Button(
                onClick = { viewModel.setTouchpadMode(true) },
                colors = ButtonDefaults.buttonColors(containerColor = if (viewModel.isTouchpadMode) Color(0xFFF27D26) else Color.Transparent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Touchpad")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // D-Pad or Touchpad
        if (!viewModel.isTouchpadMode) {
            DPad(onCommand = { viewModel.sendCommand(it) })
        } else {
            Touchpad()
        }

        Spacer(modifier = Modifier.weight(1f))

        // Bottom Controls
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ControlBtn(Icons.Default.Refresh) { viewModel.sendCommand("back") }
            ControlBtn(Icons.Default.Home) { viewModel.sendCommand("home") }
            ControlBtn(Icons.Default.Menu) { viewModel.sendCommand("menu") }
        }
    }
}

@Composable
fun DPad(onCommand: (String) -> Unit) {
    Box(modifier = Modifier.size(260.dp)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.05f), CircleShape))
        
        IconButton(onClick = { onCommand("up") }, modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp)) {
            Icon(Icons.Default.KeyboardArrowUp, null, modifier = Modifier.size(48.dp), tint = Color.White.copy(alpha = 0.6f))
        }
        IconButton(onClick = { onCommand("down") }, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)) {
            Icon(Icons.Default.KeyboardArrowDown, null, modifier = Modifier.size(48.dp), tint = Color.White.copy(alpha = 0.6f))
        }
        IconButton(onClick = { onCommand("left") }, modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp)) {
            Icon(Icons.Default.KeyboardArrowLeft, null, modifier = Modifier.size(48.dp), tint = Color.White.copy(alpha = 0.6f))
        }
        IconButton(onClick = { onCommand("right") }, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) {
            Icon(Icons.Default.KeyboardArrowRight, null, modifier = Modifier.size(48.dp), tint = Color.White.copy(alpha = 0.6f))
        }
        
        Button(
            onClick = { onCommand("ok") },
            modifier = Modifier.size(100.dp).align(Alignment.Center),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF27D26)),
            shape = CircleShape
        ) {
            Text("OK", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
    }
}

@Composable
fun Touchpad() {
    Box(
        modifier = Modifier.fillMaxWidth().height(300.dp).background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(40.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.AdsClick, null, modifier = Modifier.size(48.dp), tint = Color(0xFF8E9299))
            Text("Swipe to navigate", color = Color(0xFF8E9299), fontSize = 14.sp)
        }
    }
}

@Composable
fun ControlBtn(icon: ImageVector, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(64.dp).background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.6f))
    }
}

@Composable fun AppLauncherTab(viewModel: RemoteViewModel) { /* Implementation */ }
@Composable fun CastingTab(viewModel: RemoteViewModel) { /* Implementation */ }
@Composable fun SettingsTab(viewModel: RemoteViewModel) { /* Implementation */ }
