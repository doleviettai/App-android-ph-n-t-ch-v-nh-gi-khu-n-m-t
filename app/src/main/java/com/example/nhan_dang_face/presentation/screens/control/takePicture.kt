package com.example.nhan_dang_face.presentation.screens.control

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.concurrent.ExecutorService
import kotlin.coroutines.resumeWithException

//fun takePicture(
//    context: Context,
//    imageCapture: ImageCapture,
//    executor: ExecutorService,
//    onImageCaptured: (Bitmap) -> Unit
//) {
//    val photoFile = File.createTempFile("face_capture", ".jpg", context.cacheDir)
//    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
//
//    imageCapture.takePicture(
//        outputOptions,
//        executor,
//        object : ImageCapture.OnImageSavedCallback {
//            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
//                val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
//                onImageCaptured(bitmap)
//            }
//
//            override fun onError(exception: ImageCaptureException) {
//                Log.e("CameraCapture", "Lỗi chụp ảnh: ${exception.message}")
//            }
//        }
//    )
//}

suspend fun takePicture(
    context: Context,
    imageCapture: ImageCapture,
    executor: ExecutorService
): Bitmap {
    val photoFile = File.createTempFile("face_scan", ".jpg", context.cacheDir)
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    val result = suspendCancellableCoroutine<Bitmap> { cont ->
        imageCapture.takePicture(outputOptions, executor, object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                cont.resume(bitmap, null)
            }

            override fun onError(exception: ImageCaptureException) {
                cont.resumeWithException(exception)
            }
        })
    }
    return result
}
