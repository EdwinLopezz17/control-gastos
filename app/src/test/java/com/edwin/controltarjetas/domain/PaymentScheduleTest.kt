package com.edwin.controltarjetas.domain

import com.edwin.controltarjetas.domain.usecase.PaymentSchedule
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PaymentScheduleTest {

    @Test
    fun `returns this month when day has not passed`() {
        assertEquals(LocalDate.of(2026, 12, 20), PaymentSchedule.nextOccurrence(20, LocalDate.of(2026, 12, 5)))
    }

    @Test
    fun `returns today when day is today`() {
        assertEquals(LocalDate.of(2026, 12, 5), PaymentSchedule.nextOccurrence(5, LocalDate.of(2026, 12, 5)))
    }

    @Test
    fun `rolls to next month when day already passed`() {
        assertEquals(LocalDate.of(2027, 1, 3), PaymentSchedule.nextOccurrence(3, LocalDate.of(2026, 12, 5)))
    }

    @Test
    fun `clamps to last day of short months`() {
        assertEquals(LocalDate.of(2027, 2, 28), PaymentSchedule.nextOccurrence(31, LocalDate.of(2027, 2, 1)))
    }
}
