package com.example.testnavigation

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

class ComposePreviewActivity : ComponentActivity() {
    private lateinit var picUri: Uri
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 获取传递过来的 Uri
        picUri = intent.getParcelableExtra(PicZoomActivity.BUNDLE_KEY_PIC_URI) ?: run {
            finish()
            return
        }

        setContent {
            MaterialTheme {   // 如果没有主题，可以替换为 MaterialTheme { ... }
                ComposePreviewScreen(uri = picUri)
            }
        }
    }
}

@Composable
fun ComposePreviewScreen(uri: Uri) {
    val context = LocalContext.current
    val density = LocalDensity.current
    Box(modifier = Modifier.fillMaxSize()) {
        // 1. 使用 AndroidView 嵌入传统的 ZoomImageView（与 PicZoomActivity 一致：MATCH_PARENT + 实际区域尺寸，松手后才正确回弹到中心）
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wPx = with(density) { maxWidth.roundToPx() }
            val hPx = with(density) { maxHeight.roundToPx() }
            AndroidView(
                factory = { ctx ->
                    val dm = ctx.resources.displayMetrics
                    ZoomImageView(ctx, dm.widthPixels, dm.heightPixels).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                        PicZoomActivity.getSampledBitmapFromUri(
                            ctx,
                            uri,
                            dm.widthPixels,
                            dm.heightPixels
                        )?.let { bitmap -> setImageBitmap(bitmap) }
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
//                    view.setScreenBounds(wPx, hPx)
                }
            )
        }

        // 2. 一个 Compose 按钮，点击跳转到传统预览界面（PicZoomActivity）
        Button(
            onClick = {
                val intent = Intent(context, PicZoomActivity::class.java).apply {
                    putExtra(PicZoomActivity.BUNDLE_KEY_PIC_URI, uri)
                }
                context.startActivity(intent)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Text("切换到传统预览 (ZoomImageView)")
        }
    }
}