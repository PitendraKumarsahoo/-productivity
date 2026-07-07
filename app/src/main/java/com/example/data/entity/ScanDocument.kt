package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_documents")
data class ScanDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val folderName: String = "Scans",
    val pdfPath: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val pageCount: Int = 0
)

@Entity(tableName = "scan_pages")
data class ScanPage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val documentId: Long,
    val imagePath: String,
    val pageNumber: Int,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val isColor: Boolean = true,
    val isBw: Boolean = false
)
