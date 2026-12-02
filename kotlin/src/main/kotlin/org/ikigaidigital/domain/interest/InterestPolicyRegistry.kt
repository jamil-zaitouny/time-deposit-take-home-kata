package org.ikigaidigital.domain.interest

import org.ikigaidigital.TimeDeposit

class InterestPolicyRegistry(policies: List<InterestPolicy>) {
    private val policiesByPlanType: Map<String, InterestPolicy> = buildPolicyMap(policies)

    fun calculateMonthlyInterest(deposit: TimeDeposit): Double =
        policiesByPlanType[deposit.planType]?.calculateMonthlyInterest(deposit) ?: 0.0

    private fun buildPolicyMap(policies: List<InterestPolicy>): Map<String, InterestPolicy> {
        val mapped = policies.associateBy(InterestPolicy::planType)
        require(mapped.size == policies.size) { "Duplicate interest policy registered for plan type" }
        return mapped
    }

    companion object {
        fun default(): InterestPolicyRegistry = InterestPolicyRegistry(
            listOf(
                BasicInterestPolicy,
                StudentInterestPolicy,
                PremiumInterestPolicy
            )
        )
    }
}
