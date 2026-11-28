package com.rdagent.assistant.domain.customer

internal fun customer(
    id: Long,
    name: String = "Ravi",
    aliasName: String? = null,
    mobileNumber: String = "9000000000",
    address: String? = null,
    photoFileName: String? = null,
    active: Boolean = true,
): Customer {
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

internal fun draft(
    id: Long? = null,
    name: String = "Ravi",
    aliasName: String = "",
    mobileNumber: String = "9000000000",
    address: String = "",
    photo: PhotoChange = PhotoChange.Keep,
): CustomerDraft {
    return CustomerDraft(
        id = id,
        name = name,
        aliasName = aliasName,
        mobileNumber = mobileNumber,
        address = address,
        photo = photo,
    )
}
