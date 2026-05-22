package com.project71.salecentral.domain.usecase

import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.domain.repository.SaleRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GetSaleByIdUseCaseTest {

    private lateinit var repository: SaleRepository
    private lateinit var useCase: GetSaleByIdUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetSaleByIdUseCase(repository)
    }

    @Test
    fun `returns sale when id exists`() = runTest {
        val expected = sampleSale(id = 7L)
        coEvery { repository.getSaleById(7L) } returns expected

        val result = useCase(7L)

        assertEquals(expected, result)
    }

    @Test
    fun `returns null when id does not exist`() = runTest {
        coEvery { repository.getSaleById(999L) } returns null

        val result = useCase(999L)

        assertNull(result)
    }

    @Test
    fun `forwards the exact id to the repository`() = runTest {
        coEvery { repository.getSaleById(any()) } returns null

        useCase(123L)

        coVerify(exactly = 1) { repository.getSaleById(123L) }
    }

    private fun sampleSale(id: Long): Sale = Sale(
        id = id,
        customerName = "Maria",
        items = listOf(
            SaleItem(productName = "Item", quantity = 1, unitValue = 10.0, totalValue = 10.0),
        ),
        totalValue = 10.0,
    )
}