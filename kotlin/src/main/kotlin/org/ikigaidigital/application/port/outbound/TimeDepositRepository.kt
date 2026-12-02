package org.ikigaidigital.application.port.outbound

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.domain.model.TimeDepositWithWithdrawals

interface TimeDepositRepository {
    fun findAllWithWithdrawals(): List<TimeDepositWithWithdrawals>
    fun findAll(): List<TimeDeposit>
    fun updateBalances(deposits: List<TimeDeposit>)
}
