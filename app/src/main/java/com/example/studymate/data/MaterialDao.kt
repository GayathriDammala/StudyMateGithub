
package com.example.studymate.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDao {

    @Insert
    suspend fun insertMaterial(material: MaterialEntity)

    @Query("SELECT * FROM materials ORDER BY uploadedAt DESC")
    fun getAllMaterials(): Flow<List<MaterialEntity>>

    @Delete
    suspend fun deleteMaterial(material: MaterialEntity)
}
