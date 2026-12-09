package com.glassheart.fragilefocus.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassheart.fragilefocus.domain.PetManager
import com.glassheart.fragilefocus.domain.PetState
import com.glassheart.fragilefocus.domain.getDescription
import com.glassheart.fragilefocus.domain.getEmoji
import com.glassheart.fragilefocus.service.MonitorService
import com.glassheart.fragilefocus.ui.components.PetVisualization
import com.glassheart.fragilefocus.ui.theme.CustomColors
import androidx.compose.ui.platform.LocalContext

/**
 * 主界面
 * 显示宠物、HP条、状态信息
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    
    val manager = (context.applicationContext as com.glassheart.fragilefocus.FragileFocusApp).petManager
    val petState by manager.petState.collectAsState()
    val hp by manager.hp.collectAsState()

    // 启动监控服务
    LaunchedEffect(Unit) {
        MonitorService.start(context)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fragile Focus", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部状态信息
            StatusCard(petState = petState)
            
            // 中间宠物可视化
            PetVisualization(
                petState = petState,
                modifier = Modifier.weight(1f)
            )
            
            // 底部HP条
            HpBar(hp = hp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (petState is PetState.Dead) {
                Button(onClick = manager::revivePet) { Text("重新开始") }
            }
        }
    }
}

@Composable
private fun StatusCard(petState: PetState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "状态",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = petState.getDescription(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Text(
                text = petState.getEmoji(),
                fontSize = 32.sp
            )
        }
    }
}

@Composable
private fun HpBar(hp: Float) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "HP",
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = "${hp.toInt()}/100",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // HP进度条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(hp / 100f)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                CustomColors.HpGradientStart,
                                CustomColors.HpGradientEnd
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
            )
        }
    }
}
