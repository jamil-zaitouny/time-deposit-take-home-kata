package org.ikigaidigital.domain.interest

import org.ikigaidigital.TimeDeposit

object PremiumInterestPolicy : InterestPolicy {
    private const val MINIMUM_INTEREST_DAYS = 45
    private const val ANNUAL_RATE = 0.05
    private const val MONTHS_PER_YEAR = 12

    override val planType: String = "premium"

    override fun calculateMonthlyInterest(deposit: TimeDeposit): Double =
        if (deposit.days > MINIMUM_INTEREST_DAYS) deposit.balance * ANNUAL_RATE / MONTHS_PER_YEAR else 0.0
}
