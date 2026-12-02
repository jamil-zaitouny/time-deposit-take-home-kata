package org.ikigaidigital.domain.interest

import org.ikigaidigital.TimeDeposit

object StudentInterestPolicy : InterestPolicy {
    private val ELIGIBLE_DAYS_RANGE = 31..365
    private const val ANNUAL_RATE = 0.03
    private const val MONTHS_PER_YEAR = 12

    override val planType: String = "student"

    override fun calculateMonthlyInterest(deposit: TimeDeposit): Double =
        if (deposit.days in ELIGIBLE_DAYS_RANGE) deposit.balance * ANNUAL_RATE / MONTHS_PER_YEAR else 0.0
}
