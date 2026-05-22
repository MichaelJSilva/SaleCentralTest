package com.project71.salecentral.ui.screen.detail

import app.cash.turbine.test
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.domain.usecase.DeleteSaleUseCase
import com.project71.salecentral.domain.usecase.GetSaleByIdUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getSaleById: GetSaleByIdUseCase
    private lateinit var deleteSale: DeleteSaleUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getSaleById = mockk()
        deleteSale = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is loading with null sale`() = runTest {
        coEvery { getSaleById(any()) } returns null

        val viewModel = OrderDetailViewModel(saleId = 1L, getSaleById, deleteSale)

        val initial = viewModel.state.value
        assertTrue(initial.isLoading)
        assertNull(initial.sale)
        assertFalse(initial.isConfirmingDelete)
    }

    @Test
    fun `init loads sale from getSaleById and updates state`() = runTest {
        val sale = sampleSale(id = 7L)
        coEvery { getSaleById(7L) } returns sale

        val viewModel = OrderDetailViewModel(saleId = 7L, getSaleById, deleteSale)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(sale, state.sale)
        assertFalse(state.isLoading)
    }

    @Test
    fun `init forwards the exact saleId to the use case`() = runTest {
        coEvery { getSaleById(any()) } returns null

        OrderDetailViewModel(saleId = 42L, getSaleById, deleteSale)
        advanceUntilIdle()

        coVerify(exactly = 1) { getSaleById(42L) }
    }

    @Test
    fun `OnBackClick emits NavigateBack effect`() = runTest {
        coEvery { getSaleById(any()) } returns sampleSale(id = 1L)
        val viewModel = OrderDetailViewModel(saleId = 1L, getSaleById, deleteSale)
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(OrderDetailIntent.OnBackClick)
            assertEquals(OrderDetailEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `OnDeleteClick opens the confirmation dialog`() = runTest {
        coEvery { getSaleById(any()) } returns sampleSale(id = 1L)
        val viewModel = OrderDetailViewModel(saleId = 1L, getSaleById, deleteSale)
        advanceUntilIdle()

        viewModel.onIntent(OrderDetailIntent.OnDeleteClick)

        assertTrue(viewModel.state.value.isConfirmingDelete)
    }

    @Test
    fun `OnDeleteClick does not delete the sale`() = runTest {
        coEvery { getSaleById(any()) } returns sampleSale(id = 1L)
        coEvery { deleteSale(any()) } just Runs
        val viewModel = OrderDetailViewModel(saleId = 1L, getSaleById, deleteSale)
        advanceUntilIdle()

        viewModel.onIntent(OrderDetailIntent.OnDeleteClick)
        advanceUntilIdle()

        coVerify(exactly = 0) { deleteSale(any()) }
    }

    @Test
    fun `OnDismissDelete closes the dialog without deleting`() = runTest {
        coEvery { getSaleById(any()) } returns sampleSale(id = 1L)
        coEvery { deleteSale(any()) } just Runs
        val viewModel = OrderDetailViewModel(saleId = 1L, getSaleById, deleteSale)
        advanceUntilIdle()
        viewModel.onIntent(OrderDetailIntent.OnDeleteClick)

        viewModel.onIntent(OrderDetailIntent.OnDismissDelete)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isConfirmingDelete)
        coVerify(exactly = 0) { deleteSale(any()) }
    }

    @Test
    fun `OnConfirmDelete closes the dialog`() = runTest {
        coEvery { getSaleById(any()) } returns sampleSale(id = 1L)
        coEvery { deleteSale(any()) } just Runs
        val viewModel = OrderDetailViewModel(saleId = 1L, getSaleById, deleteSale)
        advanceUntilIdle()
        viewModel.onIntent(OrderDetailIntent.OnDeleteClick)

        viewModel.onIntent(OrderDetailIntent.OnConfirmDelete)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isConfirmingDelete)
    }

    @Test
    fun `OnConfirmDelete calls deleteSale with the correct id`() = runTest {
        coEvery { getSaleById(any()) } returns sampleSale(id = 7L)
        coEvery { deleteSale(any()) } just Runs
        val viewModel = OrderDetailViewModel(saleId = 7L, getSaleById, deleteSale)
        advanceUntilIdle()

        viewModel.onIntent(OrderDetailIntent.OnConfirmDelete)
        advanceUntilIdle()

        coVerify(exactly = 1) { deleteSale(7L) }
    }

    @Test
    fun `OnConfirmDelete emits NavigateBack effect after deletion`() = runTest {
        coEvery { getSaleById(any()) } returns sampleSale(id = 7L)
        coEvery { deleteSale(any()) } just Runs
        val viewModel = OrderDetailViewModel(saleId = 7L, getSaleById, deleteSale)
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(OrderDetailIntent.OnConfirmDelete)
            assertEquals(OrderDetailEffect.NavigateBack, awaitItem())
        }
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