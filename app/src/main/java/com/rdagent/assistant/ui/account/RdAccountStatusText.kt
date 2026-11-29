package com.rdagent.assistant.ui.account

import com.rdagent.assistant.R
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.RdAccountStatusFilter

fun RdAccountStatus.label(): Int {
    return when (this) {
        RdAccountStatus.Active -> R.string.rd_account_status_active
        RdAccountStatus.Matured -> R.string.rd_account_status_matured
        RdAccountStatus.Closed -> R.string.rd_account_status_closed
        RdAccountStatus.Inactive -> R.string.rd_account_status_inactive
    }
}

fun RdAccountStatusFilter.label(): Int {
    return when (this) {
        RdAccountStatusFilter.All -> R.string.rd_account_filter_all
        RdAccountStatusFilter.Active -> R.string.rd_account_status_active
        RdAccountStatusFilter.Matured -> R.string.rd_account_status_matured
        RdAccountStatusFilter.Closed -> R.string.rd_account_status_closed
        RdAccountStatusFilter.Inactive -> R.string.rd_account_status_inactive
    }
}
