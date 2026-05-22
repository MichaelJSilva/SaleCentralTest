package com.project71.salecentral.ui.screen.home

import app.cash.turbine.test
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.domain.model.SalesSummary
import com.project71.salecentral.domain.usecase.GetAllSalesUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getAllSales: GetAllSalesUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getAllSales = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is loading with empty sales`() = runTest {
        every { getAllSales() } returns flowOf()

        val viewModel = HomeViewModel(getAllSales)

        val initial = viewModel.homeScreenState.value
        assertTrue(initial.isLoading)
        assertTrue(initial.sales.isEmpty())
        assertEquals(0.0, initial.totalSales, 0.0)
    }

    @Test
    fun `state reflects sales emitted by use case`() = runTest {
        val sales = listOf(sampleSale(id = 1L, total = 99.8))
        val summary = SalesSummary(sales = sales, total = 99.8)
        every { getAllSales() } returns flowOf(summary)

        val viewModel = HomeViewModel(getAllSales)

        viewModel.homeScreenState.test {
            awaitItem()
            val loaded = awaitItem()
            assertEquals(sales, loaded.sales)
            assertEquals(99.8, loaded.totalSales, 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `state isLoading flips to false after first emission`() = runTest {
        val summary = SalesSummary(sales = emptyList(), total = 0.0)
        every { getAllSales() } returns flowOf(summary)

        val viewModel = HomeViewModel(getAllSales)

        viewModel.homeScreenState.test {
            val initial = awaitItem()
            assertTrue(initial.isLoading)
            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `total accumulated equals total from summary`() = runTest {
        val sales = listOf(
            sampleSale(id = 1L, total = 50.0),
            sampleSale(id = 2L, total = 75.0),
            sampleSale(id = 3L, total = 25.5),
        )
        val summary = SalesSummary(sales = sales, total = 150.5)
        every { getAllSales() } returns flowOf(summary)

        val viewModel = HomeViewModel(getAllSales)

        viewModel.homeScreenState.test {
            awaitItem()
            val loaded = awaitItem()
            assertEquals(150.5, loaded.totalSales, 0.001)
            assertEquals(3, loaded.sales.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun sampleSale(id: Long, total: Double): Sale = Sale(
        id = id,
        customerName = "Customer $id",
        items = listOf(
            SaleItem(productName = "Item", quantity = 1, unitValue = total, totalValue = total),
        ),
        totalValue = total,
    )
}