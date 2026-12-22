package tw.edu.pu.csim.tcyang.s1142380

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.edu.pu.csim.tcyang.s1142380.ui.theme.S1142380Theme

data class AnimalItem(
    val label: String,
    val displayName: String,
    val imageRes: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnimalDoodleScreen()
                }
            }
        }
    }
}

@Composable
fun AnimalDoodleScreen() {
    // 請依 res/drawable 實際檔名調整（截圖可見 fish、sheep、dove）
    val animals = remember {
        listOf(
            AnimalItem("fish", "幸福魚", R.drawable.fish),
            AnimalItem("sheep", "喜樂羊", R.drawable.sheep),
            AnimalItem("dove", "平安鴿", R.drawable.dove)
        )
    }

    var selectedAnimal by remember { mutableStateOf<AnimalItem?>(null) }
    var leftHintText by remember { mutableStateOf("上下捲動，點選動物") }
    var statusText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .displayCutoutPadding()
            .padding(8.dp)
    ) {
        // 左側：標題、動態提示、可上下捲動且可點選的動物列表
        Column(
            modifier = Modifier
                .weight(0.30f)
                .fillMaxHeight()
                .padding(end = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "動物塗鴉 (蔡岳彤)",
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = leftHintText,
                fontSize = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(animals, key = { it.label }) { animal ->
                    val isSelected = selectedAnimal?.label == animal.label
                    Image(
                        painter = painterResource(id = animal.imageRes),
                        contentDescription = animal.displayName,
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 4.dp else 1.dp,
                                color = if (isSelected) Color(0xFFFF9800) else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable {
                                selectedAnimal = animal
                                leftHintText = "請畫出 ${animal.displayName} (${animal.label})"
                                statusText = "已選擇 ${animal.displayName}，請塗鴉後按「辨識」"
                            }
                    )
                }
            }
        }

        // 右側：上方控制列 + 下方藍色外框畫布
        Column(
            modifier = Modifier
                .weight(0.70f)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = {
                    // 第五題實作辨識
                }) {
                    Text(text = "辨識", maxLines = 1, softWrap = false)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(onClick = {
                    // 第四題實作清除與提示文字
                }) {
                    Text(text = "清除", maxLines = 1, softWrap = false)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = statusText,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(width = 2.dp, color = Color.Blue)
            ) {
                // 第四題在此繪製塗鴉路徑
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    S1142380Theme {
        Greeting("Android")
    }
}