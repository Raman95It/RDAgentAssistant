package com.rdagent.assistant.domain.installment

import com.rdagent.assistant.domain.account.RdInstallment
import java.time.LocalDate

enum class InstallmentStatus {
    Pending,
    PartiallyPaid,
    Paid,
    ;

    fun stored(): String {
        return when (this) {
            Pending -> "PENDING"
            PartiallyPaid -> "PARTIALLY_PAID"
            Paid -> "PAID"
        }
    }

    companion object {
        fun fromStored(value: String): InstallmentStatus {
            return entries.first { it.stored() == value }
        }
    }
}

enum class InstallmentListFilter {
    Upcoming,
    Overdue,
}

data class Installment(
    val id: Long,
    val accountId: Long,
    val accountNumber: String,
    val customerName: String,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
    val status: InstallmentStatus,
)

data class InstallmentCorrection(
    val id: Long,
    val installmentId: Long,
    val changedAtEpochMillis: Long,
    val previousNumber: Int,
    val newNumber: Int,
    val previousDueEpochDay: Long,
    val newDueEpochDay: Long,
    val previousAmountPaise: Long,
    val newAmountPaise: Long,
)

data class InstallmentSeriesDraft(
    val accountId: Long?,
    val firstNumber: String,
    val count: String,
    val firstDueEpochDay: Long?,
    val intervalMonths: String,
    val amountRupees: String,
)

data class InstallmentWrite(
    val accountId: Long,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
    val status: InstallmentStatus = InstallmentStatus.Pending,
)

data class InstallmentCorrectionDraft(
    val installmentId: Long,
    val installmentNumber: String,
    val dueEpochDay: Long?,
    val amountRupees: String,
)

data class InstallmentCorrectionWrite(
    val installmentId: Long,
    val installmentNumber: Int,
    val dueEpochDay: Long,
    val amountPaise: Long,
    val changedAtEpochMillis: Long,
)

sealed interface GenerateInstallmentsResult {
    data class Saved(val ids: List<Long>) : GenerateInstallmentsResult

    data object MissingAccount : GenerateInstallmentsResult

    data object InvalidSeries : GenerateInstallmentsResult

    data object MissingDueDate : GenerateInstallmentsResult

    data object InvalidAmount : GenerateInstallmentsResult

    data object DuplicateNumber : GenerateInstallmentsResult
}

sealed interface CorrectInstallmentResult {
    data class Saved(val id: Long) : CorrectInstallmentResult

    data object MissingInstallment : CorrectInstallmentResult

    data object InvalidSeries : CorrectInstallmentResult

    data object MissingDueDate : CorrectInstallmentResult

    data object InvalidAmount : CorrectInstallmentResult

    data object DuplicateNumber : CorrectInstallmentResult

    data object CollectedAmount : CorrectInstallmentResult
}

object InstallmentNumbers {
    fun parsePositiveWhole(raw: String): Int? {
        val trimmed = raw.trim()
        if (!trimmed.matches(Regex("\\d+"))) {
            return null
        }
        val value = trimmed.toLongOrNull() ?: return null
        if (value <= 0L || value > Int.MAX_VALUE) {
            return null
        }
        return value.toInt()
    }
}

object InstallmentSchedule {
    fun dueDates(firstEpochDay: Long, count: Int, intervalMonths: Int): List<Long> {
        val first = LocalDate.ofEpochDay(firstEpochDay)
        return (0 until count).map { index ->
            first.plusMonths(intervalMonths.toLong() * index).toEpochDay()
        }
    }
}

object InstallmentQuery {
    fun isUpcoming(installment: Installment, todayEpochDay: Long): Boolean {
        return installment.status == InstallmentStatus.Pending && installment.dueEpochDay >= todayEpochDay
    }

    fun isOverdue(installment: Installment, todayEpochDay: Long): Boolean {
        return installment.status == InstallmentStatus.Pending && installment.dueEpochDay < todayEpochDay
    }
}

fun Installment.amountRupees(): String = RdInstallment.formatPaise(amountPaise)
