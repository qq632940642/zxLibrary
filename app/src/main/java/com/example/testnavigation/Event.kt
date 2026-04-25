package com.example.testnavigation

/**
 * 定义事件（可以写多个，代表不同类型的事件）
 */
// 普通消息事件
data class MessageEvent(val content: String)
// 登录状态事件
data class LoginEvent(val isLogin: Boolean)