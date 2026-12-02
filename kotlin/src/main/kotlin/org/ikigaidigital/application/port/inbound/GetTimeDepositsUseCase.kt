package org.ikigaidigital.application.port.inbound

import org.ikigaidigital.domain.model.TimeDepositWithWithdrawals

fun interface GetTimeDepositsUseCase {
    fun getAll(): List<TimeDepositWithWithdrawals>
}
