package com.rdagent.assistant.domain.collection

interface CustomerCollectionRepository {
    suspend fun modes(): List<PaymentMode>

    suspend fun addMode(name: String): Long

    suspend fun modeExists(name: String): Boolean

    suspend fun findMode(id: Long): PaymentMode?

    suspend fun netCollected(installmentId: Long): Long

    suspend fun referenceTaken(reference: String, excludingCollectionId: Long? = null): Boolean

    suspend fun record(write: CollectionWrite): Long

    suspend fun find(id: Long): CustomerCollection?

    suspend fun correct(write: CollectionCorrectionWrite): Long

    suspend fun reverseAllocation(
        allocationId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long

    suspend fun reverseCollection(
        collectionId: Long,
        reversedOnEpochDay: Long,
        changedAtEpochMillis: Long,
    ): Long

    suspend fun audits(collectionId: Long): List<CollectionAudit>

    suspend fun outstanding(): List<OutstandingInstallment>

    suspend fun history(customerId: Long): List<CustomerCollection>

    suspend fun summary(epochDay: Long): DailyCollectionSummary
}
