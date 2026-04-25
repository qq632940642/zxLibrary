package com.example.testnavigation

import android.content.Context
import android.graphics.Bitmap
import android.view.MotionEvent
import android.view.animation.AccelerateInterpolator
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.view.animation.TranslateAnimation
import androidx.appcompat.widget.AppCompatImageView
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

class ZoomImageView(context: Context, w: Int, h: Int) : AppCompatImageView(context) {

    companion object {
        const val NONE = 0
        const val DRAG = 1
        const val ZOOM = 2
        const val BIGGER = 3
        const val SMALLER = 4
        const val OPENSCALE = 1
        const val OPENTRANS = 2
    }

    // 当前的事件
    private var mode = NONE

    // 两触点距离
    private var beforeLength = 0f
    private var afterLength = 0f

    // 缩放的比例，越大缩放的越快
    private var scaleStep = 0.06f

    // 处理拖动变量
    private val screenW: Int
    private val screenH: Int
    private var startX = 0
    private var startY = 0
    private var stopX = 0
    private var stopY = 0
    private var trans: TranslateAnimation? = null

    // Bitmap的宽高
    private var bmWidth = 0
    private var bmHeight = 0

    // 处理超出边界的动画
    private var bitmap: Bitmap? = null
    private var maxScale = 2.0f
    private var minScale = 0.5f

    // 记录初始宽度，用于缩放回弹
    private var startWidth = 0
    private var pivotX = 0.5f
    private var pivotY = 0.5f

    // 默认开启所有动画
    private var animSwitch = OPENSCALE or OPENTRANS

    private var center: FloatArray? = null

    init {
        setPadding(0, 0, 0, 0)
        screenW = w
        screenH = h
    }

    override fun setImageBitmap(bm: Bitmap?) {
        super.setImageBitmap(bm)
        startWidth = 0
        bm?.let {
            bmWidth = it.width
            bmHeight = it.height
        }
        bitmap?.let {
            if (!it.isRecycled) it.recycle()
        }
        bitmap = bm
    }

    /**
     * 释放ImageView的Bitmap
     */
    fun recycle() {
        setImageBitmap(null)
        bitmap?.let {
            if (!it.isRecycled) it.recycle()
        }
    }

    /**
     * 计算两点间的距离
     */
    private fun spacing(event: MotionEvent): Float {
        val x = event.getX(0) - event.getX(1)
        val y = event.getY(0) - event.getY(1)
        return sqrt((x * x + y * y).toDouble()).toFloat()
    }

    /**
     * 计算两点间的中心点
     */
    private fun centerPosition(event: MotionEvent): FloatArray {
        val x = event.getX(0)
        val y = event.getY(0)
        val x1 = event.getX(1)
        val y1 = event.getY(1)
        var cx = abs((x1 - x) / 2)
        var cy = abs((y1 - y) / 2)
        cx = max(x, x1) - cx
        cy = max(y, y1) - cy
        return floatArrayOf(cx, cy)
    }

    /**
     * 设置ImageView大小等于显示的内容大小
     */
    fun setRect() {
        val scale = minOf(width.toFloat() / bmWidth, height.toFloat() / bmHeight)
        val w = (bmWidth * scale).toInt() + 1
        val h = (bmHeight * scale).toInt() + 1
        val t = top
        val l = left
        layout(l, t, l + w, t + h)
    }

    /**
     * 处理各种移动回弹
     * @param disX X的偏移
     * @param disY Y的偏移
     */
    fun rebound(disX: Int, disY: Int) {
        layout(left + disX, top + disY, left + disX + width, top + disY + height)
        if (animSwitch and OPENTRANS == 0) return
        trans = TranslateAnimation((-disX).toFloat(), 0f, (-disY).toFloat(), 0f).apply {
            interpolator = AccelerateInterpolator()
            duration = 300
        }
        startAnimation(trans)
    }

    /**
     * 处理各种缩放回弹
     */
    fun reScale(): Boolean {
        var scaleX = 1f
        var scaleY = 1f
        val oldWidth = width
        val oldHeight = height
        var l: Int
        var t: Int
        var r: Int
        var b: Int

        val centerArr = center ?: return false

        if (width > startWidth * maxScale) {
            while (width > startWidth * maxScale) {
                l = left + (centerArr[0] * width).toInt()
                t = top + (centerArr[1] * height).toInt()
                r = right - ((scaleStep - centerArr[0]) * width).toInt()
                b = bottom - ((scaleStep - centerArr[1]) * height).toInt()
                setFrame(l, t, r, b)
            }
            scaleX = oldWidth.toFloat() / width
            scaleY = oldHeight.toFloat() / height
        }
        if (width < startWidth * minScale) {
            while (width < startWidth * minScale) {
                l = left - (centerArr[0] * width).toInt()
                t = top - (centerArr[1] * height).toInt()
                r = right + ((scaleStep - centerArr[0]) * width).toInt()
                b = bottom + ((scaleStep - centerArr[1]) * height).toInt()
                setFrame(l, t, r, b)
            }
            scaleX = oldWidth.toFloat() / width
            scaleY = oldHeight.toFloat() / height
        }

        if (scaleX == 1f && scaleY == 1f) return false
        if (animSwitch and OPENSCALE == 0) {
            setRect()
            onRebound()
            return true
        }
        val scaleAnim = ScaleAnimation(
            scaleX, 1f, scaleY, 1f,
            ScaleAnimation.RELATIVE_TO_SELF, pivotX,
            ScaleAnimation.RELATIVE_TO_SELF, pivotY
        ).apply {
            duration = 300
            interpolator = AccelerateInterpolator()
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {}
                override fun onAnimationRepeat(animation: Animation?) {}
                override fun onAnimationEnd(animation: Animation?) {
                    setRect()
                    onRebound()
                }
            })
        }
        startAnimation(scaleAnim)
        return true
    }

    /**
     * 处理超范围回弹
     */
    private fun onRebound() {
        var disX = 0
        var disY = 0
        if (height < screenH) {
            disY = (screenH - height) / 2 - top
        }
        if (width < screenW) {
            disX = (screenW - width) / 2 - left
        }
        if (height >= screenH) {
            if (top > 0) disY = -top
            if (bottom < screenH) disY = screenH - bottom
        }
        if (width >= screenW) {
            if (left > 0) disX = -left
            if (right < screenW) disX = screenW - right
        }
        rebound(disX, disY)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (startWidth == 0) {
            startWidth = right - left
            setRect()
            animSwitch = 0
            onRebound()
            animSwitch = OPENSCALE or OPENTRANS
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action and MotionEvent.ACTION_MASK) {
            MotionEvent.ACTION_DOWN -> {
                mode = DRAG
                stopX = event.rawX.toInt()
                stopY = event.rawY.toInt()
                startX = event.x.toInt()
                startY = stopY - top
                if (event.pointerCount == 2) {
                    beforeLength = spacing(event)
                }
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                // 计算缩放中心点位置
                center = centerPosition(event)
                pivotX = center!![0] / width
                pivotY = center!![1] / height
                center!![0] = (center!![0] / width) * scaleStep
                center!![1] = (center!![1] / height) * scaleStep
                if (spacing(event) > 10f) {
                    mode = ZOOM
                    beforeLength = spacing(event)
                }
            }
            MotionEvent.ACTION_UP -> {
                mode = NONE
                setRect()
                if (!reScale()) onRebound()
            }
            MotionEvent.ACTION_POINTER_UP -> {
                mode = NONE
            }
            MotionEvent.ACTION_MOVE -> {
                when (mode) {
                    DRAG -> {
                        setPosition(
                            stopX - startX,
                            stopY - startY,
                            stopX + width - startX,
                            stopY - startY + height
                        )
                        stopX = event.rawX.toInt()
                        stopY = event.rawY.toInt()
                    }
                    ZOOM -> {
                        if (spacing(event) > 10f) {
                            afterLength = spacing(event)
                            val gapLength = afterLength - beforeLength
                            if (gapLength == 0f) {
                                // do nothing
                            } else if (abs(gapLength) > 5f) {
                                if (gapLength > 0) {
                                    if (width < startWidth * maxScale) {
                                        setScale(scaleStep, BIGGER)
                                    }
                                } else {
                                    if (width > startWidth * minScale) {
                                        setScale(scaleStep, SMALLER)
                                    }
                                }
                                beforeLength = afterLength
                            }
                        }
                    }
                }
            }
        }
        return true
    }

    /**
     * 实现处理缩放
     */
    private fun setScale(temp: Float, flag: Int) {
        val centerArr = center ?: return
        var l = 0
        var t = 0
        var r = 0
        var b = 0
        if (flag == BIGGER) {
            l = left - (centerArr[0] * width).toInt()
            t = top - (centerArr[1] * height).toInt()
            r = right + ((scaleStep - centerArr[0]) * width).toInt()
            b = bottom + ((scaleStep - centerArr[1]) * height).toInt()
        } else if (flag == SMALLER) {
            l = left + (centerArr[0] * width).toInt()
            t = top + (centerArr[1] * height).toInt()
            r = right - ((scaleStep - centerArr[0]) * width).toInt()
            b = bottom - ((scaleStep - centerArr[1]) * height).toInt()
        }
        setFrame(l, t, r, b)
    }

    /**
     * 实现处理拖动
     */
    private fun setPosition(left: Int, top: Int, right: Int, bottom: Int) {
        layout(left, top, right, bottom)
    }
}