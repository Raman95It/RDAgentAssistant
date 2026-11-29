package com.rdagent.assistant.data.db

object FoundationSchema {
    const val MARKER_TABLE = "foundation_marker"
    const val CUSTOMER_TABLE = "customer"
    const val RD_ACCOUNT_TABLE = "rd_account"
    const val INSTALLMENT_TABLE = "installment"
    const val INSTALLMENT_CORRECTION_TABLE = "installment_correction"
    const val BULK_INSTALLMENT_RUN_TABLE = "bulk_installment_run"
    const val PAYMENT_MODE_TABLE = "payment_mode"
    const val CUSTOMER_COLLECTION_TABLE = "customer_collection"
    const val CUSTOMER_COLLECTION_ALLOCATION_TABLE = "customer_collection_allocation"
    const val CUSTOMER_COLLECTION_AUDIT_TABLE = "customer_collection_audit"
    const val AGENT_FUNDING_TABLE = "agent_funding"
    const val AGENT_FUNDING_ALLOCATION_TABLE = "agent_funding_allocation"
    const val AGENT_RECOVERY_TABLE = "agent_recovery"
    const val AGENT_RECOVERY_ALLOCATION_TABLE = "agent_recovery_allocation"
    const val AGENT_FUND_AUDIT_TABLE = "agent_fund_audit"
    val tableNames: List<String> = listOf(
        MARKER_TABLE,
        CUSTOMER_TABLE,
        RD_ACCOUNT_TABLE,
        INSTALLMENT_TABLE,
        INSTALLMENT_CORRECTION_TABLE,
        BULK_INSTALLMENT_RUN_TABLE,
        PAYMENT_MODE_TABLE,
        CUSTOMER_COLLECTION_TABLE,
        CUSTOMER_COLLECTION_ALLOCATION_TABLE,
        CUSTOMER_COLLECTION_AUDIT_TABLE,
        AGENT_FUNDING_TABLE,
        AGENT_FUNDING_ALLOCATION_TABLE,
        AGENT_RECOVERY_TABLE,
        AGENT_RECOVERY_ALLOCATION_TABLE,
        AGENT_FUND_AUDIT_TABLE,
    )
}
