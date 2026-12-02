package org.ikigaidigital.infrastructure.config

import org.ikigaidigital.application.port.inbound.UpdateTimeDepositBalancesUseCase
import org.springframework.transaction.support.TransactionOperations

class TransactionalUpdateTimeDepositBalancesUseCase(
    private val delegate: UpdateTimeDepositBalancesUseCase,
    private val transactionOperations: TransactionOperations
) : UpdateTimeDepositBalancesUseCase {

    override fun updateAllBalances() {
        transactionOperations.executeWithoutResult {
            delegate.updateAllBalances()
        }
    }
}
