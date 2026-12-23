package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Yard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FarmBorder
import com.example.ui.theme.FarmCream
import com.example.ui.theme.FarmGrass
import com.example.ui.theme.PixelSun

@Composable
fun RpgTutorialOverlay(
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.5.dp, FarmBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = PixelSun,
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, FarmBorder),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Help, contentDescription = null, tint = FarmBorder, modifier = Modifier.size(20.dp))
                            }
                        }
                        Text(
                            text = "Hướng dẫn chơi Sunny Valley",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = FarmBorder
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Đóng", tint = FarmBorder)
                    }
                }

                Spacer(Modifier.height(16.dp))

                TutorialStepItem(
                    icon = { Icon(Icons.Default.TouchApp, contentDescription = null, tint = FarmGrass) },
                    title = "Di chuyển 360 độ",
                    desc = "Dùng Joystick ảo ở góc dưới bên trái để điều khiển nhân vật di chuyển tự do khắp nông trại và làng."
                )

                Spacer(Modifier.height(12.dp))

                TutorialStepItem(
                    icon = { Icon(Icons.Default.Yard, contentDescription = null, tint = FarmGrass) },
                    title = "Trồng trọt & Thu hoạch",
                    desc = "Cuốc đất, gieo hạt, tưới nước và thu hoạch khi cây chín. Mỗi lần thu hoạch, bạn sẽ nhận được thẻ từ vựng tiếng Anh bổ ích."
                )

                Spacer(Modifier.height(12.dp))

                TutorialStepItem(
                    icon = { Icon(Icons.Default.SmartToy, contentDescription = null, tint = FarmGrass) },
                    title = "Gặp gỡ dân làng AI",
                    desc = "Trò chuyện tiếng Anh với dân làng (Alex, Luna, Emma...) tại nhà hoặc chợ để luyện tập kỹ năng và mở rộng kiến thức."
                )

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = FarmBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text("Bỏ qua", color = Color.White)
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bắt đầu chơi", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorialStepItem(
    icon: @Composable () -> Unit,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, FarmBorder.copy(alpha = 0.3f)),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) { icon() }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = FarmBorder
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = Color(0xFF334155)
            )
        }
    }
}
