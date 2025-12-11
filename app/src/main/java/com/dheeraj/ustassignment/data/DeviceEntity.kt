package com.dheeraj.ustassignment.data

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val ip: String,
    val name: String,
    val lastSeenTimestamp: Long,
    val isOnline: Boolean
)