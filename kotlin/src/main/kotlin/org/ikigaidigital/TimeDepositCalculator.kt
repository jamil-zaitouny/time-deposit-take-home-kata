package org.ikigaidigital

import org.ikigaidigital.domain.interest.InterestPolicyRegistry
import org.ikigaidigital.domain.interest.InterestRounder

class TimeDepositCalculator @JvmOverloads constructor(
    private val policyRegistry: InterestPolicyRegistry = InterestPolicyRegistry.default()
) {
    fun updateBalance(xs: List<TimeDeposit>) {
        xs.forEach(::applyMonthlyInterest)
    }

    private fun applyMonthlyInterest(deposit: TimeDeposit) {
        val rawInterest = policyRegistry.calculateMonthlyInterest(deposit)
        deposit.balance += InterestRounder.roundToCents(rawInterest)
    }
}
