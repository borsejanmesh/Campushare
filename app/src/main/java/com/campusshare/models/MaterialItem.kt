package com.campusshare.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlin.jvm.JvmOverloads

@Serializable
data class MaterialItem @JvmOverloads constructor(
    @SerialName("id")
    val id: Int? = null,
    @SerialName("title")
    val title: String = "",
    @SerialName("subject")
    val subject: String = "",
    @SerialName("branch")
    val branch: String = "",
    @SerialName("file_url")
    val fileUrl: String = "",
    @SerialName("description")
    val description: String = "",
    @SerialName("semester")
    val semester: String = "", // 1-8
    @SerialName("category")
    val category: String = "",
    @SerialName("uploaded_by")
    val uploadedBy: String = "",
    @SerialName("timestamp")
    val timestamp: Long = System.currentTimeMillis()
)