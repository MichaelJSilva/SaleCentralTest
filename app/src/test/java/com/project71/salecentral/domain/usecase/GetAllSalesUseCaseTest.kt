package com.project71.salecentral.domain.usecase

import app.cash.turbine.test
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.domain.repository.SaleRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetAllSalesUseCaseTest {

    private lateinit var repository: SaleRepository
    private lateinit var useCase: GetAllSalesUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetAllSalesUseCase(repository)
    }

    @Test
    fun `emits empty summary when there are no sales`() = runTest {
        every { repository.getAllSales() } returns flowOf(emptyList())

        useCase().test {
            val summary = awaitItem()
            assertTrue(summary.sales.isEmpty())
            assertEquals(0.0, summary.total, 0.0)
            awaitComplete()
        }
    }

    @Test
    fun `summary total equals sum of sale totals`() = runTest {
        val sales = listOf(
            sampleSale(id = 1L, totalValue = 99.8),
            sampleSale(id = 2L, totalValue = 129.9),
            sampleSale(id = 3L, totalValue = 50.0),
        )
        every { repository.getAllSales() } returns flowOf(sales)

        useCase().test {
            val summary = awaitItem()
            assertEquals(279.7, summary.total, 0.001)
            awaitComplete()
        }
    }

    @Test
    fun `forwards sales list to summary unchanged`() = runTest {
        val sales = listOf(
            sampleSale(id = 7L, totalValue = 42.0),
            sampleSale(id = 8L, totalValue = 8.0),
        )
        every { repository.getAllSales() } returns flowOf(sales)

        useCase().test {
            val summary = awaitItem()
            assertEquals(sales, summary.sales)
            awaitComplete()
        }
    }

    @Test
    fun `re-emits a new summary when repository emits again`() = runTest {
        val first = listOf(sampleSale(id = 1L, totalValue = 10.0))
        val second = listOf(
            sampleSale(id = 1L, totalValue = 10.0),
            sampleSale(id = 2L, totalValue = 20.0),
        )
        every { repository.getAllSales() } returns flowOf(first, second)

        useCase().test {
            val firstSummary = awaitItem()
            assertEquals(10.0, firstSummary.total, 0.001)
            assertEquals(1, firstSummary.sales.size)

            val secondSummary = awaitItem()
            assertEquals(30.0, secondSummary.total, 0.001)
            assertEquals(2, secondSummary.sales.size)

            awaitComplete()
        }
    }

    private fun sampleSale(id: Long, totalValue: Double): Sale = Sale(
        id = id,
        customerName = "Customer $id",
        items = listOf(
            SaleItem(productName = "Item", quantity = 1, unitValue = totalValue, totalValue = totalValue),
        ),
        totalValue = totalValue,
    )
}