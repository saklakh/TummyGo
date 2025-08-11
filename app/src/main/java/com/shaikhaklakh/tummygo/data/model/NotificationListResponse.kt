package com.shaikhaklakh.tummygo.data.model

data class NotificationListResponse(
    val notifications: List<Notification>,
    val unreadCount: Int
)