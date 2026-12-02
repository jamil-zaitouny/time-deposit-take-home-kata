package org.ikigaidigital.integration

import com.fasterxml.jackson.databind.ObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.infrastructure.adapter.inbound.rest.generated.model.TimeDepositResponse
import org.ikigaidigital.infrastructure.adapter.inbound.rest.generated.model.WithdrawalResponse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.math.BigDecimal
import java.time.LocalDate

@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TimeDepositApiIntegrationTest {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private lateinit var handlerMapping: RequestMappingHandlerMapping

    @BeforeEach
    fun cleanDatabase() {
        jdbcTemplate.execute("""DELETE FROM withdrawals""")
        jdbcTemplate.execute("""DELETE FROM "timeDeposits"""")
    }

    @Test
    fun `given stored deposits and withdrawals when calling GET time-deposits then returns exact JSON schema`() {
        // given
        insertDeposit(1, "basic", 45, "1234567.00")
        insertDeposit(2, "student", 120, "5000.00")
        insertWithdrawal(10, 1, "500.00", "2026-01-15")
        insertWithdrawal(11, 1, "250.50", "2026-02-20")

        // when
        val response = restTemplate.getForEntity(TIME_DEPOSITS_PATH, String::class.java)
        val root = objectMapper.readTree(response.body)

        // then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.headers.contentType).isEqualTo(MediaType.APPLICATION_JSON)
        assertThat(root.isArray).isTrue()
        assertThat(root).hasSize(2)

        val firstDeposit = root[0]
        assertThat(firstDeposit.fieldNames().asSequence().toList())
            .containsExactlyInAnyOrder("id", "planType", "balance", "days", "withdrawals")
        assertThat(firstDeposit["id"].asInt()).isEqualTo(1)
        assertThat(firstDeposit["planType"].asText()).isEqualTo("basic")
        assertThat(firstDeposit["balance"].asDouble()).isEqualTo(1234567.00)
        assertThat(firstDeposit["days"].asInt()).isEqualTo(45)

        val firstWithdrawal = firstDeposit["withdrawals"][0]
        assertThat(firstWithdrawal.fieldNames().asSequence().toList())
            .containsExactlyInAnyOrder("id", "amount", "date")
        assertThat(firstWithdrawal["id"].asInt()).isEqualTo(10)
        assertThat(firstWithdrawal["amount"].decimalValue()).isEqualByComparingTo("500.00")
        assertThat(firstWithdrawal["date"].asText()).isEqualTo("2026-01-15")

        assertThat(root[1]["withdrawals"].isEmpty).isTrue()
    }

    @Test
    fun `given deposits across all plan boundaries when calling POST update-balances then persists exact balances`() {
        // given
        insertDeposit(1, "basic", 45, "1234567.00")
        insertDeposit(2, "student", 365, "1000.00")
        insertDeposit(3, "student", 366, "1000.00")
        insertDeposit(4, "premium", 45, "1000.00")
        insertDeposit(5, "premium", 46, "1000.00")
        insertDeposit(6, "basic", 30, "1000.00")
        insertDeposit(7, "premium", 60, "1000.55")
        insertWithdrawal(1, 1, "100.00", "2026-03-01")

        // when
        val updateResponse = restTemplate.postForEntity(UPDATE_BALANCES_PATH, null, Void::class.java)
        val getResponse = restTemplate.getForEntity(TIME_DEPOSITS_PATH, Array<TimeDepositResponse>::class.java)

        // then
        assertThat(updateResponse.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        assertThat(updateResponse.body).isNull()
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(getResponse.body?.map { it.balance }).containsExactly(
            1235595.81,
            1002.50,
            1000.00,
            1000.00,
            1004.17,
            1000.00,
            1004.72
        )
        assertThat(getResponse.body?.first()?.withdrawals).containsExactly(
            WithdrawalResponse(1, BigDecimal("100.00"), LocalDate.of(2026, 3, 1))
        )
    }

    @Test
    fun `given student deposit when calling POST update-balances twice then compounds persisted balance`() {
        // given
        insertDeposit(1, "student", 60, "12000.00")

        // when
        restTemplate.postForEntity(UPDATE_BALANCES_PATH, null, Void::class.java)
        restTemplate.postForEntity(UPDATE_BALANCES_PATH, null, Void::class.java)
        val getResponse = restTemplate.getForEntity(TIME_DEPOSITS_PATH, Array<TimeDepositResponse>::class.java)

        // then
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(getResponse.body?.single()?.balance).isEqualTo(12060.07)
    }

    @Test
    fun `given empty database when calling POST and GET endpoints then returns 204 and empty array`() {
        // given

        // when
        val updateResponse = restTemplate.postForEntity(UPDATE_BALANCES_PATH, null, Void::class.java)
        val getResponse = restTemplate.getForEntity(TIME_DEPOSITS_PATH, Array<TimeDepositResponse>::class.java)

        // then
        assertThat(updateResponse.statusCode).isEqualTo(HttpStatus.NO_CONTENT)
        assertThat(updateResponse.body).isNull()
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(getResponse.body).isEmpty()
    }

    @Test
    fun `given running application when inspecting Spring request mappings then exposes strictly two application endpoints`() {
        // given & when
        val applicationEndpoints = handlerMapping.handlerMethods.entries
            .filter { (_, handler) -> handler.beanType.packageName.startsWith("org.ikigaidigital") }
            .flatMap { (info, _) ->
                val methods = info.methodsCondition.methods
                val patterns = info.patternValues
                patterns.flatMap { pattern -> methods.map { method -> "${method.name} $pattern" } }
            }
        val deleteResponse = restTemplate.exchange(TIME_DEPOSITS_PATH, HttpMethod.DELETE, null, String::class.java)

        // then
        assertThat(applicationEndpoints).containsExactlyInAnyOrder(
            "GET /api/v1/time-deposits",
            "POST /api/v1/time-deposits/update-balances"
        )
        assertThat(deleteResponse.statusCode).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED)
    }

    @Test
    fun `given contract-first OpenAPI setup when requesting spec and Swagger UI then serves openapi yaml`() {
        // given & when
        val specResponse = restTemplate.getForEntity("/openapi.yaml", String::class.java)
        val swaggerResponse = restTemplate.getForEntity("/swagger-ui/index.html", String::class.java)
        val swaggerConfigResponse = restTemplate.getForEntity("/v3/api-docs/swagger-config", String::class.java)
        val swaggerConfig = objectMapper.readTree(swaggerConfigResponse.body)

        // then
        assertThat(specResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(specResponse.body).contains(TIME_DEPOSITS_PATH, UPDATE_BALANCES_PATH)
        assertThat(swaggerResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(swaggerResponse.body).contains("Swagger UI")
        assertThat(swaggerConfigResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(swaggerConfig["url"].asText()).isEqualTo("/openapi.yaml")
    }

    private fun insertDeposit(id: Int, planType: String, days: Int, balance: String) {
        jdbcTemplate.update(
            """INSERT INTO "timeDeposits" (id, "planType", days, balance) VALUES (?, ?, ?, ?)""",
            id,
            planType,
            days,
            BigDecimal(balance)
        )
    }

    private fun insertWithdrawal(id: Int, timeDepositId: Int, amount: String, date: String) {
        jdbcTemplate.update(
            """INSERT INTO withdrawals (id, "timeDepositId", amount, date) VALUES (?, ?, ?, ?)""",
            id,
            timeDepositId,
            BigDecimal(amount),
            LocalDate.parse(date)
        )
    }

    companion object {
        private const val TIME_DEPOSITS_PATH = "/api/v1/time-deposits"
        private const val UPDATE_BALANCES_PATH = "/api/v1/time-deposits/update-balances"

        @Container
        @ServiceConnection
        val postgres: PostgreSQLContainer<*> = PostgreSQLContainer("postgres:16-alpine")
    }
}
