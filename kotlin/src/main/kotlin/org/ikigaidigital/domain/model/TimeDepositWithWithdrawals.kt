package org.ikigaidigital.domain.model

import org.ikigaidigital.TimeDeposit

data class TimeDepositWithWithdrawals(
    val deposit: TimeDeposit,
    val withdrawals: List<Withdrawal>
)
