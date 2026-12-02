package org.ikigaidigital.domain.interest

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.TimeDepositCalculator
import org.junit.jupiter.api.Test

class InterestPolicyExtensibilityTest {

    @Test
    fun `given custom plan policy when updating balance then applies custom policy without modifying calculator`() {
        // given
        val vipPolicy = object : InterestPolicy {
            override val planType: String = "vip"
            override fun calculateMonthlyInterest(deposit: TimeDeposit): Double =
                if (deposit.days > 30) deposit.balance * 0.12 / 12 else 0.0
        }
        val calculator = TimeDepositCalculator(InterestPolicyRegistry(listOf(vipPolicy)))
        val deposits = listOf(TimeDeposit(1, "vip", 1000.00, 60))

        // when
        calculator.updateBalance(deposits)

        // then
        assertThat(deposits.single().balance).isEqualTo(1010.00)
    }

    @Test
    fun `given duplicate plan policies when creating registry then rejects ambiguous configuration`() {
        // given
        val duplicatePolicies = listOf(BasicInterestPolicy, BasicInterestPolicy)

        // when & then
        assertThatThrownBy { InterestPolicyRegistry(duplicatePolicies) }
            .isInstanceOf(IllegalArgumentException::class.java)
    }
}
