package tw.edu.pu.csim.tcyang.s1142380

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.edu.pu.csim.tcyang.s1142380.ui.theme.S1142380Theme

// 定義題目資料結構
data class QuizItem(
    val title: String,
    val imageRes: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnimalDrawingScreen()
                }
            }
        }
    }
}

@Composable
fun AnimalDrawingScreen() {
    // 題庫清單（請依據你專案 res/drawable 內的實際圖片名稱調整）
    val quizList = listOf(
        QuizItem("幸福魚 (fish)", R.drawable.fish),
        QuizItem("喜樂羊 (sheep)", R.drawable.sheep)
    )

    // 狀態管理
    var currentIndex by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }

    // 塗鴉筆畫路徑紀錄：儲存所有已完成的 Path，以及目前正在繪製的 Path
    val completedPaths = remember { mutableStateListOf<Path>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }
    // 用於觸發 Canvas 重繪的計數器
    var drawTrigger by remember { mutableIntStateOf(0) }

    val currentQuiz = quizList[currentIndex]

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ================= 左側欄位：標題、題目與參考圖 =================
        Column(
            modifier = Modifier
                .weight(0.32f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "動物塗鴉 (蔡岳彤)",
                fontSize = 20.sp
            )

            Text(
                text = "請畫出 ${currentQuiz.title}",
                fontSize = 18.sp
            )

            // 顯示目前題目對應的動物圖示
            Image(
                painter = painterResource(id = currentQuiz.imageRes),
                contentDescription = currentQuiz.title,
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color.Black, CircleShape)
            )
        }

        // 右側：上方控制列 + 下方藍色外框畫布
        Column(
            modifier = Modifier
                .weight(0.68f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 上方操作列：辨識、清除、切換題目與狀態提示文字
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        // 第五題辨識邏輯預留位置
                        statusMessage = "正在準備辨識..."
                    }
                ) {
                    Text("辨識")
                }

                // 第四題：按清除按鈕，可清除塗鴉，及出現提示文字
                Button(
                    onClick = {
                        completedPaths.clear()
                        currentPath = null
                        drawTrigger++
                        statusMessage = "已清除塗鴉，請重新繪製"
                    }
                ) {
                    Text("清除")
                }

                // 切換下一題按鈕（若第2/3題是透過點擊圖片或按鈕切換題目）
                Button(
                    onClick = {
                        currentIndex = (currentIndex + 1) % quizList.size
                        completedPaths.clear()
                        currentPath = null
                        drawTrigger++
                        statusMessage = "請在畫布塗鴉，再按「辨識」"
                    }
                ) {
                    Text("換題")
                }

                Text(
                    text = statusMessage,
                    fontSize = 16.sp
                )
            }

            // 第四題：右方自由塗鴉畫布（藍色外框）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFDF8FF))
                    .border(3.dp, Color(0xFF3F51B5))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset: Offset ->
                                    val newPath = Path().apply {
                                        moveTo(offset.x, offset.y)
                                    }
                                    currentPath = newPath
                                    drawTrigger++
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentPath?.lineTo(change.position.x, change.position.y)
                                    drawTrigger++
                                },
                                onDragEnd = {
                                    currentPath?.let {
                                        completedPaths.add(it)
                                    }
                                    currentPath = null
                                    drawTrigger++
                                },
                                onDragCancel = {
                                    currentPath = null
                                    drawTrigger++
                                }
                            )
                        }
                ) {
                    // 讀取 drawTrigger 確保每次拖曳或清除都會即時重繪
                    val trigger = drawTrigger

                    // 繪製所有已完成筆畫
                    completedPaths.forEach { path ->
                        drawPath(
                            path = path as androidx.compose.ui.graphics.Path,
                            color = Color.Black,
                            style = Stroke(
                                width = 10f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // 繪製手指正在拖曳中的筆畫
                    currentPath?.let { path ->
                        drawPath(
                            path = path as androidx.compose.ui.graphics.Path,
                            color = Color.Black,
                            style = Stroke(
                                width = 10f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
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