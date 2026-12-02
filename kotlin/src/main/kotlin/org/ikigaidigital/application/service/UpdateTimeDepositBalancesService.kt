package org.ikigaidigital.application.service

import org.ikigaidigital.TimeDepositCalculator
import org.ikigaidigital.application.port.inbound.UpdateTimeDepositBalancesUseCase
import org.ikigaidigital.application.port.outbound.TimeDepositRepository

class UpdateTimeDepositBalancesService(
    private val repository: TimeDepositRepository,
    private val calculator: TimeDepositCalculator
) : UpdateTimeDepositBalancesUseCase {

    override fun updateAllBalances() {
        val deposits = repository.findAll()
        if (deposits.isEmpty()) return
        calculator.updateBalance(deposits)
        repository.updateBalances(deposits)
    }
}
