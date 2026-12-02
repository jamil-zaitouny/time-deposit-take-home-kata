package org.ikigaidigital.infrastructure.config

import org.ikigaidigital.TimeDepositCalculator
import org.ikigaidigital.application.port.inbound.GetTimeDepositsUseCase
import org.ikigaidigital.application.port.inbound.UpdateTimeDepositBalancesUseCase
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.ikigaidigital.application.service.GetTimeDepositsService
import org.ikigaidigital.application.service.UpdateTimeDepositBalancesService
import org.ikigaidigital.domain.interest.BasicInterestPolicy
import org.ikigaidigital.domain.interest.InterestPolicy
import org.ikigaidigital.domain.interest.InterestPolicyRegistry
import org.ikigaidigital.domain.interest.PremiumInterestPolicy
import org.ikigaidigital.domain.interest.StudentInterestPolicy
import org.ikigaidigital.infrastructure.adapter.outbound.persistence.JdbcTimeDepositRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.support.TransactionOperations

@Configuration
class TimeDepositConfiguration {

    @Bean
    fun basicInterestPolicy(): InterestPolicy = BasicInterestPolicy

    @Bean
    fun studentInterestPolicy(): InterestPolicy = StudentInterestPolicy

    @Bean
    fun premiumInterestPolicy(): InterestPolicy = PremiumInterestPolicy

    @Bean
    fun interestPolicyRegistry(policies: List<InterestPolicy>): InterestPolicyRegistry =
        InterestPolicyRegistry(policies)

    @Bean
    fun timeDepositCalculator(policyRegistry: InterestPolicyRegistry): TimeDepositCalculator =
        TimeDepositCalculator(policyRegistry)

    @Bean
    fun timeDepositRepository(jdbcTemplate: JdbcTemplate): TimeDepositRepository =
        JdbcTimeDepositRepository(jdbcTemplate)

    @Bean
    fun getTimeDepositsUseCase(repository: TimeDepositRepository): GetTimeDepositsUseCase =
        GetTimeDepositsService(repository)

    @Bean
    fun updateTimeDepositBalancesUseCase(
        repository: TimeDepositRepository,
        calculator: TimeDepositCalculator,
        transactionOperations: TransactionOperations
    ): UpdateTimeDepositBalancesUseCase = TransactionalUpdateTimeDepositBalancesUseCase(
        delegate = UpdateTimeDepositBalancesService(repository, calculator),
        transactionOperations = transactionOperations
    )
}
