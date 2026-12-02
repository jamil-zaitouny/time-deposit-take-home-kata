package org.ikigaidigital.infrastructure.adapter.inbound.rest

import org.ikigaidigital.domain.model.TimeDepositWithWithdrawals
import org.ikigaidigital.domain.model.Withdrawal
import org.ikigaidigital.infrastructure.adapter.inbound.rest.generated.model.TimeDepositResponse
import org.ikigaidigital.infrastructure.adapter.inbound.rest.generated.model.WithdrawalResponse

fun TimeDepositWithWithdrawals.toResponse(): TimeDepositResponse =
    TimeDepositResponse(
        id = deposit.id,
        planType = deposit.planType,
        balance = deposit.balance,
        days = deposit.days,
        withdrawals = withdrawals.map(Withdrawal::toResponse)
    )

private fun Withdrawal.toResponse(): WithdrawalResponse =
    WithdrawalResponse(
        id = id,
        amount = amount,
        date = date
    )
