package com.zx.library

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.text.TextUtils
import androidx.annotation.RequiresPermission
import java.util.regex.Pattern

/**
 * 通用公共工具类
 * 网络判断、手机号、邮箱、字符串、手机号脱敏、时间、密码校验等
 */
object AppUtils {

    //region 网络相关
    /**
     * 判断网络是否可用
     */
    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                    || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            return networkInfo?.isConnected ?: false
        }
    }
    //endregion

    //region 正则校验
    /**
     * 校验手机号（国内11位）
     */
    fun isPhoneNumber(phone: String): Boolean {
        if (TextUtils.isEmpty(phone)) return false
        val regex = "^1[3-9]\\d{9}$"
        return Pattern.matches(regex, phone)
    }

    /**
     * 校验邮箱
     */
    fun isEmail(email: String): Boolean {
        if (TextUtils.isEmpty(email)) return false
        val regex = "^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+\$"
        return Pattern.matches(regex, email)
    }

    /**
     * 简单密码校验：6-20位字母数字组合
     */
    fun isSimplePwd(pwd: String): Boolean {
        if (TextUtils.isEmpty(pwd)) return false
        val regex = "^[A-Za-z0-9]{6,20}$"
        return Pattern.matches(regex, pwd)
    }
    //endregion

    //region 字符串常用
    /**
     * 判断字符串是否为空
     */
    fun isEmpty(str: String?): Boolean {
        return str.isNullOrBlank()
    }

    /**
     * 字符串非空
     */
    fun isNotEmpty(str: String?): Boolean {
        return !isEmpty(str)
    }
    //endregion

    //region 脱敏工具（项目超常用）
    /**
     * 手机号中间4位脱敏 138****1234
     */
    fun phoneDesensitize(phone: String): String {
        return if (isPhoneNumber(phone)) {
            phone.replace(Regex("(\\d{3})\\d{4}(\\d{4})"), "$1****$2")
        } else phone
    }

    /**
     * 邮箱用户名脱敏
     */
    fun emailDesensitize(email: String): String {
        if (!isEmail(email)) return email
        val split = email.split("@")
        val name = split[0]
        val domain = split[1]
        return if (name.length > 2) {
            name.first() + "***" + name.last() + "@$domain"
        } else email
    }
    //endregion

    //region 版本、设备简单工具
    /**
     * 获取安卓系统版本号
     */
    fun getAndroidVersion(): Int {
        return Build.VERSION.SDK_INT
    }
    //endregion
}