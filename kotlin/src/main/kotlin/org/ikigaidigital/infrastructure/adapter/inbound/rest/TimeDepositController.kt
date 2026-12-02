package org.ikigaidigital.infrastructure.adapter.inbound.rest

import org.ikigaidigital.application.port.inbound.GetTimeDepositsUseCase
import org.ikigaidigital.application.port.inbound.UpdateTimeDepositBalancesUseCase
import org.ikigaidigital.domain.model.TimeDepositWithWithdrawals
import org.ikigaidigital.infrastructure.adapter.inbound.rest.generated.api.TimeDepositsApi
import org.ikigaidigital.infrastructure.adapter.inbound.rest.generated.model.TimeDepositResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class TimeDepositController(
    private val getTimeDepositsUseCase: GetTimeDepositsUseCase,
    private val updateTimeDepositBalancesUseCase: UpdateTimeDepositBalancesUseCase
) : TimeDepositsApi {

    override fun getTimeDeposits(): ResponseEntity<List<TimeDepositResponse>> =
        ResponseEntity.ok(getTimeDepositsUseCase.getAll().map(TimeDepositWithWithdrawals::toResponse))

    override fun updateTimeDepositBalances(): ResponseEntity<Unit> {
        updateTimeDepositBalancesUseCase.updateAllBalances()
        return ResponseEntity.noContent().build()
    }
}
