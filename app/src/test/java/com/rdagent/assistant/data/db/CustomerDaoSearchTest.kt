package com.rdagent.assistant.data.db

import android.app.Application
import androidx.room.Room
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class CustomerDaoSearchTest {
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun searchMatchesNameMobileIdNobodyAndInactive() = runBlocking {
        val dao = database.customerDao()
        dao.insert(customer(id = 12, name = "Meena", mobileNumber = "9811111111"))
        dao.insert(customer(id = 15, name = "Arun", mobileNumber = "9822222222", active = false))

        assertEquals(listOf(12L), dao.search("mee").map { it.id })
        assertEquals(listOf(12L), dao.search("98111").map { it.id })
        assertEquals(listOf(12L), dao.search("12").map { it.id })
        assertEquals(emptyList<Long>(), dao.search("nobody").map { it.id })
        val inactive = dao.search("arun")
        assertEquals(listOf(15L), inactive.map { it.id })
        assertFalse(inactive.single().active)
    }

    private fun customer(
        id: Long,
        name: String,
        mobileNumber: String,
        active: Boolean = true,
    ): CustomerEntity {
        return CustomerEntity(
            id = id,
            name = name,
            aliasName = null,
            mobileNumber = mobileNumber,
            address = null,
            photoFileName = null,
            active = active,
        )
    }
}
