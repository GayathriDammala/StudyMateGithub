package com.example.studymate.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AssignmentDao {

    // Save a new assignment
    @Insert
    suspend fun insertAssignment(assignment: AssignmentEntity)

    // Retrieve all assignments
    @Query("SELECT * FROM assignments ORDER BY deadline ASC")
    fun getAllAssignments(): Flow<List<AssignmentEntity>>

    // Update an existing assignment
    @Update
    suspend fun updateAssignment(assignment: AssignmentEntity)

    // Delete an assignment
    @Delete
    suspend fun deleteAssignment(assignment: AssignmentEntity)

    // Retrieve an assignment using its ID
    @Query("SELECT * FROM assignments WHERE id = :id")
    suspend fun getAssignmentById(id: Int): AssignmentEntity?
}
