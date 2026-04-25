package com.example.testnavigation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import java.io.IOException

class PicZoomActivity : FragmentActivity() {
    private var img_container: LinearLayout? = null
    private var imageView: ZoomImageView? = null
    private var img_pic: ImageView? = null
    private var img_loading: TextView? = null

    private var picUri: Uri? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pic_room)
        init()
        val bundle = getIntent().getExtras()
        if (null != bundle) {
            picUri = bundle.getParcelable<Uri?>(BUNDLE_KEY_PIC_URI)
        }
        Log.i(TAG, "获取到图片uri： " + picUri)
        val container_lp = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        img_container!!.setLayoutParams(container_lp)
        imageView = ZoomImageView(
            this, this.bigImageViewWidth,
            this.bigImageViewHeight
        )
        img_container!!.addView(imageView, container_lp)
        img_container!!.setOnClickListener(View.OnClickListener { v: View? -> finish() })

        loadBitmapAsync(picUri!!, this.bigImageViewWidth, this.bigImageViewHeight)
    }

    private fun init() {
        img_pic = findViewById<ImageView>(R.id.img_pic)
        img_container = findViewById<LinearLayout>(R.id.img_container)
        img_loading = findViewById<TextView>(R.id.img_loading)
    }

    private fun loadBitmapAsync(uri: Uri, targetWidth: Int, targetHeight: Int) {
        var targetWidth = targetWidth
        var targetHeight = targetHeight
        if (targetWidth <= 0 || targetHeight <= 0) {
            val metrics = getResources().getDisplayMetrics()
            targetWidth = metrics.widthPixels
            targetHeight = metrics.heightPixels
        }

        val finalTargetWidth = targetWidth
        val finalTargetHeight = targetHeight
        AsyncTask.execute(Runnable {
            try {
                val bitmap: Bitmap? =
                    getSampledBitmapFromUri(this, uri, finalTargetWidth, finalTargetHeight)
                runOnUiThread(Runnable {
                    if (bitmap != null) {
                        img_pic!!.setVisibility(View.GONE)
                        img_loading!!.setVisibility(View.GONE)
                        imageView!!.setImageBitmap(bitmap)
                    } else {
                        Log.i(TAG, "load fail")
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
                Log.i(TAG, "load fail")
            }
        })
    }

    val bigImageViewWidth: Int
        get() {
            val dm = getResources().getDisplayMetrics()
            this.getWindowManager().getDefaultDisplay().getMetrics(dm)
            return dm.widthPixels
        }

    val bigImageViewHeight: Int
        get() {
            val dm = getResources().getDisplayMetrics()
            this.getWindowManager().getDefaultDisplay().getMetrics(dm)
            return dm.heightPixels
        }

    companion object {
        private const val TAG = "PicZoomActivity"

        var BUNDLE_KEY_PIC_URI: String = "PIC_URI"

        @Throws(IOException::class)
        fun getSampledBitmapFromUri(
            context: Context,
            uri: Uri,
            reqWidth: Int,
            reqHeight: Int
        ): Bitmap? {
            val resolver = context.getContentResolver()
            val options = BitmapFactory.Options()
            options.inJustDecodeBounds = true // 只读取图片尺寸，不加载到内存

            resolver.openInputStream(uri).use { `in` ->
                BitmapFactory.decodeStream(`in`, null, options)
            }
            // 计算采样率
            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)

            // 真正解码
            options.inJustDecodeBounds = false
            resolver.openInputStream(uri).use { `in` ->
                return BitmapFactory.decodeStream(`in`, null, options)
            }
        }

        private fun calculateInSampleSize(
            options: BitmapFactory.Options,
            reqWidth: Int,
            reqHeight: Int
        ): Int {
            val height = options.outHeight
            val width = options.outWidth
            var inSampleSize = 1

            if (height > reqHeight || width > reqWidth) {
                val halfHeight = height / 2
                val halfWidth = width / 2

                while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth
                ) {
                    inSampleSize *= 2
                }
            }
            return inSampleSize
        }
    }
}
