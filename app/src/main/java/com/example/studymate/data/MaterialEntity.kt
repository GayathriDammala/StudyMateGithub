
package com.example.studymate.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "materials")
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fileName: String,
    val fileType: String,
    val filePath: String,
    val uploadedAt: Long = System.currentTimeMillis()
)
