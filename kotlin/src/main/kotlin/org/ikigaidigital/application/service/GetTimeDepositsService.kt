package org.ikigaidigital.application.service

import org.ikigaidigital.application.port.inbound.GetTimeDepositsUseCase
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.ikigaidigital.domain.model.TimeDepositWithWithdrawals

class GetTimeDepositsService(
    private val repository: TimeDepositRepository
) : GetTimeDepositsUseCase {

    override fun getAll(): List<TimeDepositWithWithdrawals> =
        repository.findAllWithWithdrawals()
}
