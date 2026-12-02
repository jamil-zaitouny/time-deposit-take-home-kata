package org.ikigaidigital.domain.interest

import org.ikigaidigital.TimeDeposit

interface InterestPolicy {
    val planType: String
    fun calculateMonthlyInterest(deposit: TimeDeposit): Double
}
