package com.rdagent.assistant.data.customer

import com.rdagent.assistant.data.db.CustomerDao
import com.rdagent.assistant.data.db.CustomerEntity
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.CustomerDraft
import com.rdagent.assistant.domain.customer.CustomerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomCustomerRepository @Inject constructor(
    private val dao: CustomerDao,
    private val photos: CustomerPhotoStore,
) : CustomerRepository {
    override suspend fun findById(id: Long): Customer? = withContext(Dispatchers.IO) {
        dao.findById(id)?.toCustomer()
    }

    override suspend fun findByMobile(mobileNumber: String): Customer? = withContext(Dispatchers.IO) {
        dao.findByMobile(mobileNumber)?.toCustomer()
    }

    override suspend fun save(draft: CustomerDraft): Long = withContext(Dispatchers.IO) {
        val existing = draft.id?.let { dao.findById(it) }
        val alias = draft.aliasName.ifEmpty { null }
        val address = draft.address.ifEmpty { null }
        val stored = CustomerEntity(
            id = existing?.id ?: 0,
            name = draft.name,
            aliasName = alias,
            mobileNumber = draft.mobileNumber,
            address = address,
            photoFileName = existing?.photoFileName,
            active = existing?.active ?: true,
        )
        val id = if (existing == null) {
            dao.insert(stored)
        } else {
            dao.update(stored)
            existing.id
        }
        val photoFileName = photos.commit(
            customerId = id,
            previousFileName = existing?.photoFileName,
            change = draft.photo,
            saveAccepted = true,
        )
        if (photoFileName != existing?.photoFileName) {
            dao.update(stored.copy(id = id, photoFileName = photoFileName))
        }
        id
    }

    override suspend fun setActive(id: Long, active: Boolean): Customer = withContext(Dispatchers.IO) {
        val existing = dao.findById(id) ?: error("Customer $id was not found")
        val updated = existing.copy(active = active)
        dao.update(updated)
        updated.toCustomer()
    }

    override suspend fun search(query: String): List<Customer> = withContext(Dispatchers.IO) {
        dao.search(query).map { it.toCustomer() }
    }

    override suspend fun photoPath(fileName: String): String? = withContext(Dispatchers.IO) {
        photos.pathFor(fileName)
    }
}

private fun CustomerEntity.toCustomer(): Customer {
    return Customer(
        id = id,
        name = name,
        aliasName = aliasName,
        mobileNumber = mobileNumber,
        address = address,
        photoFileName = photoFileName,
        active = active,
    )
}
