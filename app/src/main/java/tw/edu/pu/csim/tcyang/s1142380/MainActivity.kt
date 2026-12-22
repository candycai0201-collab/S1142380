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
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.edu.pu.csim.tcyang.s1142380.ui.theme.S1142380Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S1142380Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier, name: String) {
    Column(modifier = modifier) {
        Text( "動物塗鴉(蔡岳彤)" )

        Spacer(modifier = Modifier.height(20.dp))

        Image(
            painter = painterResource(id = R.drawable.fish),
            contentDescription = "sheep",
            modifier = Modifier.size(150.dp)
        )

        Image(
            painter = painterResource(id = R.drawable.sheep),
            contentDescription = "sheep",
            modifier = Modifier.size(150.dp)
        )

    }
}
@Composable
fun AnimalDoodleScreen() {
    var statusText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }


    val animalImages = listOf(
        R.drawable.fish,
        R.drawable.sheep,
        R.drawable.dove
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .displayCutoutPadding()
            .padding(8.dp)
    ) {
        // 左側：標題、提示、可上下捲動的動物列表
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
                text = "上下捲動，點選動物",
                fontSize = 15.sp,
                maxLines = 1,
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
                items(animalImages) { imageRes ->
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = "動物圖示",
                        modifier = Modifier
                            .size(110.dp)
                            .clickable {
                                // 第三題實作點選事件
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
                    // 第四題 / 第五題實作辨識
                }) {
                    Text(text = "辨識", maxLines = 1, softWrap = false)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(onClick = {
                    // 第四題實作清除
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