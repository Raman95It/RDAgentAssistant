package com.rdagent.assistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customer WHERE id = :id")
    suspend fun findById(id: Long): CustomerEntity?

    @Query("SELECT * FROM customer WHERE mobileNumber = :mobileNumber LIMIT 1")
    suspend fun findByMobile(mobileNumber: String): CustomerEntity?

    @Insert
    suspend fun insert(entity: CustomerEntity): Long

    @Update
    suspend fun update(entity: CustomerEntity)

    @Query(
        """
        SELECT * FROM customer
        WHERE trim(:query) = ''
           OR instr(lower(name), lower(trim(:query))) > 0
           OR instr(lower(mobileNumber), lower(trim(:query))) > 0
           OR instr(CAST(id AS TEXT), trim(:query)) > 0
        ORDER BY name COLLATE NOCASE
        """,
    )
    suspend fun search(query: String): List<CustomerEntity>
}
