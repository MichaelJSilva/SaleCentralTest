package com.project71.salecentral.domain.usecase

import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.domain.repository.SaleRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InsertSaleUseCaseTest {

    private lateinit var repository: SaleRepository
    private lateinit var useCase: InsertSaleUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = InsertSaleUseCase(repository)
    }

    @Test
    fun `inserts sale and returns generated id`() = runTest {
        val sale = sampleSale()
        coEvery { repository.insertSale(sale) } returns 42L

        val result = useCase(sale)

        assertTrue(result.isSuccess)
        assertEquals(42L, result.getOrNull())
        coVerify(exactly = 1) { repository.insertSale(sale) }
    }

    @Test
    fun `forwards the exact sale to the repository`() = runTest {
        val sale = sampleSale()
        coEvery { repository.insertSale(any()) } returns 1L

        useCase(sale)

        coVerify(exactly = 1) { repository.insertSale(sale) }
    }

    @Test
    fun `returns failure when repository throws`() = runTest {
        val sale = sampleSale()
        val error = RuntimeException("db error")
        coEvery { repository.insertSale(sale) } throws error

        val result = useCase(sale)

        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }

    @Test
    fun `failure result preserves the original exception type`() = runTest {
        val sale = sampleSale()
        coEvery { repository.insertSale(sale) } throws IllegalStateException("constraint violation")

        val result = useCase(sale)

        assertNotNull(result.exceptionOrNull())
        assertTrue(result.exceptionOrNull() is IllegalStateException)
    }

    private fun sampleSale(): Sale = Sale(
        customerName = "Maria",
        items = listOf(
            SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
        ),
        totalValue = 99.8,
    )
}