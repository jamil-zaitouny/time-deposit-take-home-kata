package org.ikigaidigital.domain.interest

import java.math.BigDecimal
import java.math.RoundingMode

object InterestRounder {
    private const val DECIMAL_PLACES = 2

    fun roundToCents(interest: Double): Double =
        BigDecimal(interest).setScale(DECIMAL_PLACES, RoundingMode.HALF_UP).toDouble()
}
