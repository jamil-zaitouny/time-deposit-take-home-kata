package org.ikigaidigital

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class TimeDepositCalculatorTest {

    private val calculator = TimeDepositCalculator()

    @ParameterizedTest
    @CsvSource(
        "basic, 1000.00, -1, 1000.00",
        "basic, 1000.00, 0, 1000.00",
        "basic, 1000.00, 30, 1000.00",
        "basic, 1000.00, 31, 1000.83",
        "basic, 1234567.00, 45, 1235595.81",
        "basic, 1000.00, 400, 1000.83",
        "student, 1000.00, 30, 1000.00",
        "student, 1000.00, 31, 1002.50",
        "student, 1000.00, 365, 1002.50",
        "student, 1000.00, 366, 1000.00",
        "premium, 1000.00, 30, 1000.00",
        "premium, 1000.00, 45, 1000.00",
        "premium, 1000.00, 46, 1004.17",
        "premium, 1000.00, 500, 1004.17",
        "unknown, 1000.00, 100, 1000.00",
        "Basic, 1000.00, 100, 1000.00",
        "basic, 0.00, 60, 0.00",
        "basic, 102.00, 60, 102.09",
        "basic, 126.00, 60, 126.10",
        "premium, 1000.55, 60, 1004.7199999999999"
    )
    fun `given time deposit when updating balance then matches original calculator result`(
        planType: String,
        initialBalance: Double,
        days: Int,
        expectedBalance: Double
    ) {
        // given
        val deposits = listOf(TimeDeposit(1, planType, initialBalance, days))

        // when
        calculator.updateBalance(deposits)

        // then
        assertThat(deposits.single().balance).isEqualTo(expectedBalance)
    }

    @Test
    fun `given multiple deposits when updating balances in one batch then calculates each independently`() {
        // given
        val deposits = listOf(
            TimeDeposit(1, "basic", 1234567.00, 45),
            TimeDeposit(2, "student", 2400.00, 100),
            TimeDeposit(3, "premium", 2400.00, 60),
            TimeDeposit(4, "premium", 2400.00, 45)
        )

        // when
        calculator.updateBalance(deposits)

        // then
        assertThat(deposits.map { it.balance }).containsExactly(
            1235595.81,
            2406.00,
            2410.00,
            2400.00
        )
    }

    @Test
    fun `given empty deposit list when updating balances then succeeds without error`() {
        // given
        val deposits = emptyList<TimeDeposit>()

        // when
        calculator.updateBalance(deposits)

        // then
        assertThat(deposits).isEmpty()
    }

    @Test
    fun `given student deposit when updating balances twice then compounds accurately`() {
        // given
        val deposits = listOf(TimeDeposit(1, "student", 12000.00, 60))

        // when
        calculator.updateBalance(deposits)
        calculator.updateBalance(deposits)

        // then
        assertThat(deposits.single().balance).isEqualTo(12060.07)
    }
}
