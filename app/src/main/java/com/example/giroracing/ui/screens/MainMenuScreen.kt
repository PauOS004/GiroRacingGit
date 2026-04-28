package com.example.giroracing.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.giroracing.R

@Composable
fun MainMenuScreen(
    displayName: String?,
    isOffline: Boolean,
    onPlayClick: () -> Unit,
    onShopClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF4CAF50), Color(0xFF1B5E20))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isOffline) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.SignalWifiOff,
                        contentDescription = null,
                        tint = Color(0xFFFFCDD2),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(id = R.string.offline),
                        color = Color(0xFFFFCDD2),
                        fontSize = 13.sp
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Row {
                MenuIconButton(Icons.Default.Settings, onClick = onSettingsClick)
                Spacer(modifier = Modifier.width(8.dp))
                MenuIconButton(Icons.Default.Person, onClick = onProfileClick)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                val titleText = stringResource(id = R.string.app_name).uppercase()
                Text(
                    text = titleText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF003300),
                    modifier = Modifier.offset(2.dp, 2.dp),
                    textAlign = TextAlign.Center,
                    softWrap = false
                )
                Text(
                    text = titleText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    softWrap = false
                )
            }

            if (displayName != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = R.string.welcome_user, displayName),
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            GameButton(
                text = stringResource(id = R.string.play),
                containerColor = Color(0xFFE10600),
                contentColor = Color.White,
                onClick = onPlayClick,
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            GameButton(
                text = stringResource(id = R.string.leaderboard),
                containerColor = Color(0xFFFF8F00),
                contentColor = Color.White,
                onClick = onLeaderboardClick,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            GameButton(
                text = stringResource(id = R.string.shop),
                containerColor = Color(0xFFFFD600),
                contentColor = Color(0xFF424242),
                onClick = onShopClick,
                fontSize = 22.sp
            )
        }
    }
}

@Composable
private fun MenuIconButton(icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.15f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun GameButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    fontSize: TextUnit
) {
    Box(
        modifier = Modifier
            .shadow(12.dp, RoundedCornerShape(24.dp))
            .widthIn(min = 200.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.2f))
            .padding(bottom = 6.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(containerColor)
                .border(4.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(horizontal = 32.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
