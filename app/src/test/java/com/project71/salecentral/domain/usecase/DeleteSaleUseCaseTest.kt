package com.project71.salecentral.domain.usecase

import com.project71.salecentral.domain.repository.SaleRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class DeleteSaleUseCaseTest {

    private lateinit var repository: SaleRepository
    private lateinit var useCase: DeleteSaleUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = DeleteSaleUseCase(repository)
    }

    @Test
    fun `forwards the exact id to the repository`() = runTest {
        coEvery { repository.deleteSale(any()) } just Runs

        useCase(42L)

        coVerify(exactly = 1) { repository.deleteSale(42L) }
    }

    @Test
    fun `does not call repository with a different id`() = runTest {
        coEvery { repository.deleteSale(any()) } just Runs

        useCase(7L)

        coVerify(exactly = 0) { repository.deleteSale(8L) }
        coVerify(exactly = 1) { repository.deleteSale(7L) }
    }

    @Test
    fun `propagates exception from repository`() = runTest {
        val error = RuntimeException("db error")
        coEvery { repository.deleteSale(any()) } throws error

        try {
            useCase(1L)
            fail("Expected exception to be thrown")
        } catch (e: Exception) {
            assertEquals(error, e)
        }
    }
}