package org.ikigaidigital.infrastructure.adapter.inbound.rest

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.domain.model.TimeDepositWithWithdrawals
import org.ikigaidigital.domain.model.Withdrawal
import org.ikigaidigital.infrastructure.adapter.inbound.rest.generated.model.TimeDepositResponse
import org.ikigaidigital.infrastructure.adapter.inbound.rest.generated.model.WithdrawalResponse
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class TimeDepositRestMapperTest {

    @Test
    fun `given domain deposit with withdrawals when mapping to response then produces OpenAPI DTO`() {
        // given
        val domainItem = TimeDepositWithWithdrawals(
            deposit = TimeDeposit(1, "basic", 1234.56, 45),
            withdrawals = listOf(Withdrawal(7, 1, BigDecimal("100.50"), LocalDate.of(2026, 3, 1)))
        )

        // when
        val response = domainItem.toResponse()

        // then
        assertThat(response).isEqualTo(
            TimeDepositResponse(
                id = 1,
                planType = "basic",
                balance = 1234.56,
                days = 45,
                withdrawals = listOf(WithdrawalResponse(7, BigDecimal("100.50"), LocalDate.of(2026, 3, 1)))
            )
        )
    }
}
