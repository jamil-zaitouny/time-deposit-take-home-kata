package org.ikigaidigital.application.service

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.TimeDepositCalculator
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.ikigaidigital.domain.model.TimeDepositWithWithdrawals
import org.ikigaidigital.domain.model.Withdrawal
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class TimeDepositServiceTest {

    @Test
    fun `given stored deposits and withdrawals when getting all deposits then returns combined aggregates`() {
        // given
        val deposit = TimeDeposit(1, "basic", 1000.00, 45)
        val withdrawal = Withdrawal(10, 1, BigDecimal("50.00"), LocalDate.of(2026, 1, 15))
        val repository = InMemoryTimeDepositRepository(listOf(deposit), listOf(withdrawal))
        val service = GetTimeDepositsService(repository)

        // when
        val result = service.getAll()

        // then
        assertThat(result).containsExactly(TimeDepositWithWithdrawals(deposit, listOf(withdrawal)))
    }

    @Test
    fun `given stored deposits when updating all balances then recalculates and persists updated balances`() {
        // given
        val repository = InMemoryTimeDepositRepository(
            deposits = listOf(
                TimeDeposit(1, "basic", 1000.00, 45),
                TimeDeposit(2, "student", 2400.00, 100),
                TimeDeposit(3, "premium", 2400.00, 60)
            )
        )
        val service = UpdateTimeDepositBalancesService(repository, TimeDepositCalculator())

        // when
        service.updateAllBalances()

        // then
        assertThat(repository.findAll().map { it.balance }).containsExactly(1000.83, 2406.00, 2410.00)
        assertThat(repository.updateCallCount).isEqualTo(1)
    }

    @Test
    fun `given no stored deposits when updating all balances then skips persistence write`() {
        // given
        val repository = InMemoryTimeDepositRepository(emptyList())
        val service = UpdateTimeDepositBalancesService(repository, TimeDepositCalculator())

        // when
        service.updateAllBalances()

        // then
        assertThat(repository.updateCallCount).isZero()
    }

    private class InMemoryTimeDepositRepository(
        deposits: List<TimeDeposit>,
        private val withdrawals: List<Withdrawal> = emptyList()
    ) : TimeDepositRepository {
        private val storedDeposits = deposits.map { it.copy() }.toMutableList()
        var updateCallCount: Int = 0

        override fun findAllWithWithdrawals(): List<TimeDepositWithWithdrawals> =
            storedDeposits.map { deposit ->
                TimeDepositWithWithdrawals(
                    deposit = deposit.copy(),
                    withdrawals = withdrawals.filter { it.timeDepositId == deposit.id }
                )
            }

        override fun findAll(): List<TimeDeposit> =
            storedDeposits.map { it.copy() }

        override fun updateBalances(deposits: List<TimeDeposit>) {
            updateCallCount++
            val updatedById = deposits.associateBy { it.id }
            storedDeposits.forEach { existing ->
                updatedById[existing.id]?.let { existing.balance = it.balance }
            }
        }
    }
}
