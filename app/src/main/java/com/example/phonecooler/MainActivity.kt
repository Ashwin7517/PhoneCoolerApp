package com.example.phonecooler

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PhoneCoolerApp(context = this)
        }
    }
}

enum class HeatLevel {
    NONE, LOW, CRITICAL
}

data class AppInfo(
    val name: String,
    val packageName: String,
    val heatLevel: HeatLevel
)

@Composable
fun PhoneCoolerApp(context: Context) {
    val installedApps = listOf(
        AppInfo("BGMI / PUBG", "com.pubg.imobile", HeatLevel.CRITICAL),
        AppInfo("Instagram", "com.instagram.android", HeatLevel.CRITICAL),
        AppInfo("WhatsApp", "com.whatsapp", HeatLevel.LOW),
        AppInfo("Spotify", "com.spotify.music", HeatLevel.LOW),
        AppInfo("Calculator", "com.android.calculator2", HeatLevel.NONE),
        AppInfo("Calendar", "com.google.android.calendar", HeatLevel.NONE)
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("App Heat Monitor", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        LazyColumn {
            items(installedApps) { app ->
                AppRow(app = app, context = context)
            }
        }
    }
}

@Composable
fun AppRow(app: AppInfo, context: Context) {
    val bgColor = when (app.heatLevel) {
        HeatLevel.CRITICAL -> Color(0xFFFFEBEB)
        HeatLevel.LOW -> Color(0xFFE8F5E9)
        HeatLevel.NONE -> Color(0xFFE3F2FD)
    }
    val borderColor = when (app.heatLevel) {
        HeatLevel.CRITICAL -> Color.Red
        HeatLevel.LOW -> Color(0xFF4CAF50)
        HeatLevel.NONE -> Color(0xFF2196F3)
    }
    val textColor = when (app.heatLevel) {
        HeatLevel.CRITICAL -> Color.Red
        HeatLevel.LOW -> Color(0xFF2E7D32)
        HeatLevel.NONE -> Color(0xFF1565C0)
    }
    val statusText = when (app.heatLevel) {
        HeatLevel.CRITICAL -> "Critical Drain (Tap STOP)"
        HeatLevel.LOW -> "Slight Heating"
        HeatLevel.NONE -> "Cool / Safe"
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(borderColor))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = app.name, fontWeight = FontWeight.Bold, color = textColor, fontSize = 16.sp)
                Text(text = statusText, color = textColor.copy(alpha = 0.8f), fontSize = 12.sp)
            }
            if (app.heatLevel != HeatLevel.NONE) {
                Button(
                    onClick = { 
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${app.packageName}")
                        }
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (app.heatLevel == HeatLevel.CRITICAL) Color.Red else Color(0xFF4CAF50)
                    )
                ) {
                    Text("STOP")
                }
            } else {
                Text("Safe", color = textColor, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 16.dp))
            }
        }
    }
}
