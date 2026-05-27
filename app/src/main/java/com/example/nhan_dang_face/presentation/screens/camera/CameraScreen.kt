package com.example.nhan_dang_face.presentation.screens.camera

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.camera.core.ImageCapture
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.nhan_dang_face.presentation.screens.control.analyzeFaceWithGemini
import com.example.nhan_dang_face.presentation.screens.control.parseGeminiResponse
import com.example.nhan_dang_face.presentation.screens.control.takePicture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

private const val API_KEY = ""
const val API_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-2.0-flash:generateContent?key=$API_KEY"

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun CameraScreen(navController: NavHostController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    var scanning by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf(0) } // 0 = chính diện, 1 = mặt phải, 2 = mặt trái

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { innerPadding ->

        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            CameraPreviewView(imageCapture)
            DiamondOverlay()

            if (scanning) {
                FaceScanAnimationOverlay()
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(onClick = {
                    scanning = true
                    Toast.makeText(context, "Đang đánh giá khuôn mặt... Hãy để yên vài giây", Toast.LENGTH_SHORT).show()

                    coroutineScope.launch(Dispatchers.IO) {
                        // Bước 1: Mặt chính diện
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Hãy canh giữa khung mặt để AI phân tích", Toast.LENGTH_LONG).show()
                        }
                        delay(3000)
                        val frontBitmap = takePicture(context, imageCapture, cameraExecutor)
                        delay(2000)

                        // Bước 2: Mặt bên phải
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Hãy quay sang phải để AI phân tích mặt trái", Toast.LENGTH_LONG).show()
                        }
                        delay(3000)
                        val rightBitmap = takePicture(context, imageCapture, cameraExecutor)
                        delay(2000)

                        // Bước 3: Mặt bên trái
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Hãy quay sang trái để AI hoàn tất phân tích", Toast.LENGTH_LONG).show()
                        }
                        delay(3000)
                        val leftBitmap = takePicture(context, imageCapture, cameraExecutor)

                        // Phân tích ảnh mặt chính diện (hoặc kết hợp nếu muốn nâng cao)
                        val (comment, products) = analyzeFaceWithGemini(frontBitmap)

                        withContext(Dispatchers.Main) {
                            scanning = false
                            Toast.makeText(context, "Phân tích hoàn tất. Đang chuyển đến kết quả...", Toast.LENGTH_SHORT).show()
                            delay(1000)
                            val commentEncoded = Uri.encode(comment)
                            val productEncoded = Uri.encode(products.joinToString("|"))
                            navController.navigate("result/$commentEncoded/$productEncoded")
                        }
                    }
                }) {
                    Text("Chụp và tư vấn")
                }
            }
        }
    }
}

@Composable
fun FaceScanAnimationOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "scanAnim"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val lineY = size.height * offsetY
        drawLine(
            color = Color.Green,
            start = Offset(0f, lineY),
            end = Offset(size.width, lineY),
            strokeWidth = 3.dp.toPx()
        )
    }
}

