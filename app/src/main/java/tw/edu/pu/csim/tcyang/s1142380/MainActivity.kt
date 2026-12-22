package tw.edu.pu.csim.tcyang.s1142380

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.asAndroidPath
import tw.edu.pu.csim.tcyang.s1142380.ui.theme.S1142380Theme

// 定義題目資料結構
data class QuizItem(
    val label: String,
    val chineseName: String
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
                    DoodleQuizScreen()
                }
            }
        }
    }
}

@Composable
fun DoodleQuizScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isRecognizing by remember { mutableStateOf(false) }

    val quizList = remember {
        listOf(
            QuizItem("fish", "幸福魚",),
            QuizItem("sheep", "喜樂羊",),
            QuizItem("dove", "平安鴿",)
        )
    }
    var currentIndex by remember { mutableIntStateOf(0) }

    val completedPaths = remember { mutableStateListOf<Path>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }
    var drawTrigger by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 左側題目區（可依第 2-3 題替換為你的 LazyColumn 動物清單）
        Column(
            modifier = Modifier
                .weight(0.32f)
                .fillMaxHeight()
                .background(Color.White)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "請畫出 ${quizList[currentIndex].chineseName} (${quizList[currentIndex].label})",
                fontSize = 18.sp
            )
        }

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
                    enabled = !isRecognizing,
                    onClick = {
                        // 第五題：若畫布沒有任何筆畫，提示「請先塗鴉」
                        if (completedPaths.isEmpty() && currentPath == null) {
                            statusMessage = "請先塗鴉"
                            return@Button
                        }

                        val pathsToRecognize = buildList {
                            addAll(completedPaths)
                            currentPath?.let { add(it) }
                        }

                        val targetLabel = quizList[currentIndex].label // 例如 "fish"、"sheep"、"dove"

                        coroutineScope.launch {
                            isRecognizing = true
                            statusMessage = "辨識中..."

                            val predictedLabel = withContext(Dispatchers.Default) {
                                val sketchBitmap = pathsToRecognize.toSketchBitmap(
                                    size = 224, // 若模型輸入非 224，請依第一題模板調整
                                    strokeWidthPx = 18f
                                )
                                try {
                                    recognizeWithAutoDrawModel(context, sketchBitmap)
                                } finally {
                                    sketchBitmap.recycle()
                                }
                            }

                            statusMessage = if (predictedLabel.isBlank()) {
                                "辨識失敗，請再試一次"
                            } else if (predictedLabel.equals(targetLabel, ignoreCase = true)) {
                                "辨識結果: $predictedLabel，答對了！"
                            } else {
                                "辨識結果: $predictedLabel，與題目不符！"
                            }
                            isRecognizing = false
                        }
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

                // 切換下一題按鈕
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
                    .border(BorderStroke(3.dp, Color(0xFF3F51B5)))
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
                    if (trigger >= 0) {
                        completedPaths.forEach { path ->
                            drawPath(
                                path = path,
                                color = Color.Black,
                                style = Stroke(
                                    width = 10f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        currentPath?.let { path ->
                            drawPath(
                                path = path,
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
}
private fun List<androidx.compose.ui.graphics.Path>.toSketchBitmap(
    size: Int = 224,
    paddingPx: Float = 20f,
    strokeWidthPx: Float = 18f
): android.graphics.Bitmap {
    val androidPaths = map { it.asAndroidPath() }
    val bounds = android.graphics.RectF()
    val pathBounds = android.graphics.RectF()

    androidPaths.forEachIndexed { index, path ->
        path.computeBounds(pathBounds, true)
        if (index == 0) bounds.set(pathBounds) else bounds.union(pathBounds)
    }

    val bitmap = android.graphics.Bitmap.createBitmap(
        size,
        size,
        android.graphics.Bitmap.Config.ARGB_8888
    )
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    if (bounds.width() <= 0f && bounds.height() <= 0f) return bitmap

    val availW = (size - paddingPx * 2f).coerceAtLeast(1f)
    val availH = (size - paddingPx * 2f).coerceAtLeast(1f)
    val scale = minOf(
        availW / bounds.width().coerceAtLeast(1f),
        availH / bounds.height().coerceAtLeast(1f)
    )

    val scaledW = bounds.width() * scale
    val scaledH = bounds.height() * scale
    val dx = (size - scaledW) / 2f - bounds.left * scale
    val dy = (size - scaledH) / 2f - bounds.top * scale

    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        style = android.graphics.Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        strokeCap = android.graphics.Paint.Cap.ROUND
        strokeJoin = android.graphics.Paint.Join.ROUND
    }

    canvas.save()
    canvas.translate(dx, dy)
    canvas.scale(scale, scale)
    androidPaths.forEach { canvas.drawPath(it, paint) }
    canvas.restore()

    return bitmap
}

private fun recognizeWithAutoDrawModel(
    context: android.content.Context,
    bitmap: android.graphics.Bitmap
): String {
    // 這裡請接上第一題專案原本的模型推論呼叫（例如 ImageClassifier / TensorFlow Lite 等）
    return ""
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