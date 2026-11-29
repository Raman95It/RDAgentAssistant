package com.rdagent.assistant.domain.account

enum class RdAccountStatus {
    Active,
    Matured,
    Closed,
    Inactive,
    ;

    fun stored(): String = name.uppercase()

    companion object {
        fun fromStored(value: String): RdAccountStatus {
            return entries.first { it.stored() == value }
        }
    }
}

enum class RdAccountStatusFilter {
    All,
    Active,
    Matured,
    Closed,
    Inactive,
}

data class RdAccount(
    val id: Long,
    val customerId: Long,
    val customerName: String,
    val accountNumber: String,
    val installmentPaise: Long,
    val openingEpochDay: Long?,
    val maturityEpochDay: Long?,
    val interestRate: String?,
    val status: RdAccountStatus,
)

data class RdAccountDraft(
    val id: Long?,
    val customerId: Long?,
    val accountNumber: String,
    val installmentRupees: String,
    val openingEpochDay: Long?,
    val maturityEpochDay: Long?,
    val interestRate: String,
    val status: RdAccountStatus = RdAccountStatus.Active,
)

data class RdAccountWrite(
    val id: Long?,
    val customerId: Long,
    val accountNumber: String,
    val installmentPaise: Long,
    val openingEpochDay: Long?,
    val maturityEpochDay: Long?,
    val interestRate: String?,
    val status: RdAccountStatus,
)

sealed interface SaveRdAccountResult {
    data class Saved(val id: Long) : SaveRdAccountResult

    data object MissingAccountNumber : SaveRdAccountResult

    data object MissingCustomer : SaveRdAccountResult

    data object AccountNumberAlreadyUsed : SaveRdAccountResult

    data object InvalidInstallment : SaveRdAccountResult
}

object RdInstallment {
    fun parseRupeesToPaise(raw: String): Long? {
        val trimmed = raw.trim()
        if (!trimmed.matches(Regex("\\d+(\\.\\d{1,2})?"))) {
            return null
        }
        val parts = trimmed.split('.')
        val rupees = parts[0].toLong()
        val fraction = when (parts.size) {
            1 -> 0L
            else -> parts[1].padEnd(2, '0').toLong()
        }
        val paise = rupees * 100 + fraction
        return paise.takeIf { it > 0 }
    }

    fun formatPaise(paise: Long): String {
        val rupees = paise / 100
        val fraction = kotlin.math.abs(paise % 100)
        return "%d.%02d".format(rupees, fraction)
    }
}

object RdAccountQuery {
    fun matches(account: RdAccount, query: String, status: RdAccountStatus?): Boolean {
        if (status != null && account.status != status) {
            return false
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return true
        }
        val needle = trimmed.lowercase()
        return account.accountNumber.lowercase().contains(needle) ||
            account.customerName.lowercase().contains(needle)
    }
}
