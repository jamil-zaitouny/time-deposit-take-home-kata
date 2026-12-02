package org.ikigaidigital.integration

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatCode
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.flywaydb.core.Flyway
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.application.port.inbound.UpdateTimeDepositBalancesUseCase
import org.ikigaidigital.infrastructure.adapter.outbound.persistence.JdbcTimeDepositRepository
import org.ikigaidigital.infrastructure.config.TransactionalUpdateTimeDepositBalancesUseCase
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DataSourceTransactionManager
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.springframework.transaction.support.TransactionTemplate
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Testcontainers
class DatabaseMigrationAndTransactionIntegrationTest {

    @Test
    fun `given schema and seed migrations when applied to PostgreSQL then seeds expected data and advances sequences`() {
        // given
        val dataSource = createDataSource()
        val flyway = Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration", "classpath:db/seed")
            .cleanDisabled(false)
            .load()
        flyway.clean()

        // when
        flyway.migrate()
        val jdbcTemplate = JdbcTemplate(dataSource)
        val repository = JdbcTimeDepositRepository(jdbcTemplate)
        val seededDeposits = repository.findAllWithWithdrawals()

        // then
        assertThat(seededDeposits).hasSize(4)
        assertThat(seededDeposits.sumOf { it.withdrawals.size }).isEqualTo(3)
        jdbcTemplate.update(
            """INSERT INTO "timeDeposits" ("planType", days, balance) VALUES ('basic', 10, 500.00)"""
        )
        assertThat(repository.findAll()).hasSize(5)
    }

    @Test
    fun `given transactional use case when delegate fails after write then rolls back PostgreSQL changes`() {
        // given
        val dataSource = createDataSource()
        val flyway = Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .cleanDisabled(false)
            .load()
        flyway.clean()
        flyway.migrate()
        val jdbcTemplate = JdbcTemplate(dataSource)
        val repository = JdbcTimeDepositRepository(jdbcTemplate)
        jdbcTemplate.update(
            """INSERT INTO "timeDeposits" (id, "planType", days, balance) VALUES (1, 'basic', 45, 1000.00)"""
        )
        val transactionTemplate = TransactionTemplate(DataSourceTransactionManager(dataSource))
        val failingUseCase = TransactionalUpdateTimeDepositBalancesUseCase(
            delegate = UpdateTimeDepositBalancesUseCase {
                repository.updateBalances(listOf(TimeDeposit(1, "basic", 1000.83, 45)))
                error("Simulated mid-batch failure")
            },
            transactionOperations = transactionTemplate
        )

        // when & then
        assertThatThrownBy { failingUseCase.updateAllBalances() }
            .isInstanceOf(IllegalStateException::class.java)
        assertThat(repository.findAll().single().balance).isEqualTo(1000.00)
    }

    @Test
    fun `given empty deposit list when calling repository updateBalances directly then performs no-op`() {
        // given
        val dataSource = createDataSource()
        val repository = JdbcTimeDepositRepository(JdbcTemplate(dataSource))

        // when & then
        assertThatCode { repository.updateBalances(emptyList()) }
            .doesNotThrowAnyException()
    }

    private fun createDataSource(): DriverManagerDataSource =
        DriverManagerDataSource(postgres.jdbcUrl, postgres.username, postgres.password)

    companion object {
        @Container
        val postgres: PostgreSQLContainer<*> = PostgreSQLContainer("postgres:16-alpine")
    }
}
