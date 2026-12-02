package org.ikigaidigital.infrastructure.adapter.outbound.persistence

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.ikigaidigital.domain.model.TimeDepositWithWithdrawals
import org.ikigaidigital.domain.model.Withdrawal
import org.springframework.jdbc.core.JdbcTemplate
import java.math.BigDecimal
import java.math.RoundingMode
import java.sql.ResultSet

class JdbcTimeDepositRepository(
    private val jdbcTemplate: JdbcTemplate
) : TimeDepositRepository {

    override fun findAllWithWithdrawals(): List<TimeDepositWithWithdrawals> {
        val deposits = findAll()
        if (deposits.isEmpty()) return emptyList()
        val withdrawalsByDepositId = findAllWithdrawals().groupBy(Withdrawal::timeDepositId)
        return deposits.map { deposit ->
            TimeDepositWithWithdrawals(
                deposit = deposit,
                withdrawals = withdrawalsByDepositId[deposit.id].orEmpty()
            )
        }
    }

    override fun findAll(): List<TimeDeposit> =
        jdbcTemplate.query(SELECT_DEPOSITS_SQL) { rs, _ -> rs.toTimeDeposit() }

    override fun updateBalances(deposits: List<TimeDeposit>) {
        if (deposits.isEmpty()) return
        jdbcTemplate.batchUpdate(
            UPDATE_BALANCE_SQL,
            deposits,
            deposits.size
        ) { statement, deposit ->
            statement.setBigDecimal(1, deposit.balance.toDatabaseBalance())
            statement.setInt(2, deposit.id)
        }
    }

    private fun findAllWithdrawals(): List<Withdrawal> =
        jdbcTemplate.query(SELECT_WITHDRAWALS_SQL) { rs, _ -> rs.toWithdrawal() }

    private fun ResultSet.toTimeDeposit(): TimeDeposit =
        TimeDeposit(
            id = getInt("id"),
            planType = getString("planType"),
            balance = getBigDecimal("balance").toDouble(),
            days = getInt("days")
        )

    private fun ResultSet.toWithdrawal(): Withdrawal =
        Withdrawal(
            id = getInt("id"),
            timeDepositId = getInt("timeDepositId"),
            amount = getBigDecimal("amount"),
            date = getDate("date").toLocalDate()
        )

    private fun Double.toDatabaseBalance(): BigDecimal =
        BigDecimal.valueOf(this).setScale(2, RoundingMode.HALF_UP)

    private companion object {
        const val SELECT_DEPOSITS_SQL =
            """SELECT id, "planType", days, balance FROM "timeDeposits" ORDER BY id"""
        const val SELECT_WITHDRAWALS_SQL =
            """SELECT id, "timeDepositId", amount, date FROM withdrawals ORDER BY id"""
        const val UPDATE_BALANCE_SQL =
            """UPDATE "timeDeposits" SET balance = ? WHERE id = ?"""
    }
}
