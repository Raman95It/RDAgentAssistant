package com.rdagent.assistant.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FoundationSchemaTest {
    @Test
    fun databaseListsOnlyTheMarkerTable() {
        assertEquals(
            listOf(
                "foundation_marker",
                "customer",
                "rd_account",
                "installment",
                "installment_correction",
                "bulk_installment_run",
                "payment_mode",
                "customer_collection",
                "customer_collection_allocation",
                "customer_collection_audit",
                "agent_funding",
                "agent_funding_allocation",
                "agent_recovery",
                "agent_recovery_allocation",
                "agent_fund_audit",
            ),
            FoundationSchema.tableNames,
        )
        val joined = FoundationSchema.tableNames.joinToString(" ")
        assertFalse(joined.contains("remittance"))
    }
}
