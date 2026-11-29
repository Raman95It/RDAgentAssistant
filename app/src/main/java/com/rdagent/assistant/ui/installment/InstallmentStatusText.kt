package com.rdagent.assistant.ui.installment

import com.rdagent.assistant.R
import com.rdagent.assistant.domain.installment.InstallmentListFilter
import com.rdagent.assistant.domain.installment.InstallmentStatus

fun InstallmentStatus.label(): Int {
    return when (this) {
        InstallmentStatus.Pending -> R.string.installment_status_pending
        InstallmentStatus.PartiallyPaid -> R.string.installment_status_partial
        InstallmentStatus.Paid -> R.string.installment_status_paid
    }
}

fun InstallmentListFilter.label(): Int {
    return when (this) {
        InstallmentListFilter.Upcoming -> R.string.installment_filter_upcoming
        InstallmentListFilter.Overdue -> R.string.installment_filter_overdue
    }
}
