package com.rdagent.assistant.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = FoundationSchema.CUSTOMER_TABLE,
    indices = [Index(value = ["mobileNumber"], unique = true)],
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val aliasName: String?,
    val mobileNumber: String,
    val address: String?,
    val photoFileName: String?,
    val active: Boolean,
)
