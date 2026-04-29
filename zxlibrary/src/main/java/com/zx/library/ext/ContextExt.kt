package com.zx.library.ext

import android.content.Context
import android.widget.Toast

fun Context.toast(
    duration: Int = Toast.LENGTH_SHORT,
    block: () -> CharSequence
) {
    Toast.makeText(this, block(), duration).show()
}

fun Context.toast(
    msg: CharSequence,
    duration: Int = Toast.LENGTH_SHORT
) {
    Toast.makeText(this, msg, duration).show()
}