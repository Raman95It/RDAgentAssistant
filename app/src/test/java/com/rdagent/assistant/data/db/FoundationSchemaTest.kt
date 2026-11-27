package com.rdagent.assistant.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FoundationSchemaTest {
    @Test
    fun databaseListsOnlyTheMarkerTable() {
        assertEquals(listOf("foundation_marker"), FoundationSchema.tableNames)
        val joined = FoundationSchema.tableNames.joinToString(" ")
        assertFalse(joined.contains("customer"))
        assertFalse(joined.contains("account"))
        assertFalse(joined.contains("collection"))
        assertFalse(joined.contains("financial"))
    }
}
