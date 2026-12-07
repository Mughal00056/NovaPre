package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val folderName: String,
    val payloadJson: String,
    val thumbnailPath: String?,
    val durationMs: Long,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "saved_presets")
data class SavedPresetEntity(
    @PrimaryKey val id: String,
    val payloadJson: String,
    val isSaved: Boolean,
    val isCustom: Boolean,
    val updatedAt: Long
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val name: String,
    val createdAt: Long
)
