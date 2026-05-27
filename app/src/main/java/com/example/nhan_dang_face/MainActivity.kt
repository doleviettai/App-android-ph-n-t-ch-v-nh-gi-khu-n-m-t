package com.example.nhan_dang_face

import android.Manifest.permission.CAMERA
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nhan_dang_face.presentation.navigation.App
import com.example.nhan_dang_face.presentation.screens.camera.CameraScreen
import com.example.nhan_dang_face.presentation.screens.camera.ResultScreen
import com.example.nhan_dang_face.ui.theme.Nhan_dang_faceTheme

private const val CAMERA_PERMISSION_REQUEST_CODE = 1001

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Kiểm tra quyền CAMERA trước khi xin
        if (ContextCompat.checkSelfPermission(this, CAMERA)
            != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        }

        setContent {
            Nhan_dang_faceTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "onboarding"
                ) {
                    composable("onboarding") {
                        App(navController = navController)
                    }
                    composable("camera") { CameraScreen(navController) } // <- truyền navController
                    composable("result/{comment}/{products}") { backStackEntry ->
                        val comment = backStackEntry.arguments?.getString("comment") ?: ""
                        val products = backStackEntry.arguments?.getString("products")?.split("|") ?: emptyList()

                        ResultScreen(comment, products)
//                        ResultScreen(comment)
                    }


                }
            }
        }
    }

    // ⬇️ Đặt trong MainActivity
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                // Quyền được cấp
            } else {
                // Người dùng từ chối quyền, nên xử lý logic tại đây
                Toast.makeText(this, "Bạn cần cấp quyền Camera để sử dụng app", Toast.LENGTH_LONG).show()
            }
        }
    }
}




//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text(
//        text = "Hello $name!",
//        modifier = modifier
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    Nhan_dang_faceTheme {
//        Greeting("Android")
//    }
//}