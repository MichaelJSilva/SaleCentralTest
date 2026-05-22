package com.project71.salecentral.ui.screen.sale

import app.cash.turbine.test
import com.project71.salecentral.R
import com.project71.salecentral.domain.usecase.InsertSaleUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewSaleViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var insertSale: InsertSaleUseCase
    private lateinit var viewModel: NewSaleViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        insertSale = mockk()
        viewModel = NewSaleViewModel(insertSale)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has quantity defaulted to 1`() {
        assertEquals("1", viewModel.state.value.productDraft.quantity)
    }

    @Test
    fun `initial state has empty customer and items`() {
        val state = viewModel.state.value
        assertEquals("", state.customerName)
        assertTrue(state.items.isEmpty())
        assertFalse(state.isSaveEnabled)
        assertFalse(state.isSaving)
    }

    @Test
    fun `OnCustomerNameChange updates customer name`() {
        viewModel.handleIntent(NewSaleScreenIntent.OnCustomerNameChange("Maria"))

        assertEquals("Maria", viewModel.state.value.customerName)
    }

    @Test
    fun `OnQuantityChange and OnUnitValueChange recompute item total`() {
        viewModel.handleIntent(NewSaleScreenIntent.OnQuantityChange("3"))
        viewModel.handleIntent(NewSaleScreenIntent.OnUnitValueChange("10.5"))

        assertEquals(31.5, viewModel.state.value.productDraft.itemTotal, 0.001)
    }

    @Test
    fun `isAddItemEnabled is true when draft is fully valid`() {
        viewModel.handleIntent(NewSaleScreenIntent.OnProductNameChange("Camiseta"))
        viewModel.handleIntent(NewSaleScreenIntent.OnQuantityChange("2"))
        viewModel.handleIntent(NewSaleScreenIntent.OnUnitValueChange("49.9"))

        assertTrue(viewModel.state.value.isAddItemEnabled)
    }

    @Test
    fun `isAddItemEnabled is false when product name is blank`() {
        viewModel.handleIntent(NewSaleScreenIntent.OnQuantityChange("2"))
        viewModel.handleIntent(NewSaleScreenIntent.OnUnitValueChange("49.9"))

        assertFalse(viewModel.state.value.isAddItemEnabled)
    }

    @Test
    fun `OnAddItemClick adds item to list and resets product draft`() {
        addValidItem(name = "Camiseta", quantity = "2", unitValue = "49.9")

        val state = viewModel.state.value
        assertEquals(1, state.items.size)
        assertEquals("Camiseta", state.items.first().productName)
        assertEquals(99.8, state.items.first().totalValue, 0.001)
        assertEquals("", state.productDraft.name)
        assertEquals("1", state.productDraft.quantity)
        assertEquals("", state.productDraft.unitValue)
    }

    @Test
    fun `OnAddItemClick is no-op when draft is invalid`() {
        viewModel.handleIntent(NewSaleScreenIntent.OnAddItemClick)

        assertTrue(viewModel.state.value.items.isEmpty())
    }

    @Test
    fun `OnRemoveItemClick shrinks the items list and recomputes total`() {
        addValidItem(name = "Item 1", quantity = "1", unitValue = "10")
        addValidItem(name = "Item 2", quantity = "1", unitValue = "20")

        viewModel.handleIntent(NewSaleScreenIntent.OnRemoveItemClick(0))

        val state = viewModel.state.value
        assertEquals(1, state.items.size)
        assertEquals("Item 2", state.items.first().productName)
        assertEquals(20.0, state.orderTotal, 0.001)
    }

    @Test
    fun `isSaveEnabled is true when at least one item exists`() {
        addValidItem(name = "Item", quantity = "1", unitValue = "10")

        assertTrue(viewModel.state.value.isSaveEnabled)
    }

    @Test
    fun `OnCancelClick emits NavigateBack effect`() = runTest {
        viewModel.effects.test {
            viewModel.handleIntent(NewSaleScreenIntent.OnCancelClick)
            assertEquals(NewSaleEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `OnSaveClick is no-op when no items added`() = runTest {
        coEvery { insertSale(any()) } returns Result.success(1L)

        viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
        advanceUntilIdle()

        coVerify(exactly = 0) { insertSale(any()) }
    }

    @Test
    fun `successful save emits NavigateBack effect`() = runTest {
        addValidItem(name = "Item", quantity = "1", unitValue = "10")
        coEvery { insertSale(any()) } returns Result.success(42L)

        viewModel.effects.test {
            viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
            assertEquals(NewSaleEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `successful save calls insertSale exactly once`() = runTest {
        addValidItem(name = "Item", quantity = "1", unitValue = "10")
        coEvery { insertSale(any()) } returns Result.success(1L)

        viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
        advanceUntilIdle()

        coVerify(exactly = 1) { insertSale(any()) }
    }

    @Test
    fun `successful save resets isSaving back to false`() = runTest {
        addValidItem(name = "Item", quantity = "1", unitValue = "10")
        coEvery { insertSale(any()) } returns Result.success(1L)

        viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isSaving)
    }

    @Test
    fun `failed save emits ShowError effect with retry message`() = runTest {
        addValidItem(name = "Item", quantity = "1", unitValue = "10")
        coEvery { insertSale(any()) } returns Result.failure(RuntimeException("db error"))

        viewModel.effects.test {
            viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
            val effect = awaitItem()
            assertTrue(effect is NewSaleEffect.ShowError)
            assertEquals(R.string.new_sale_save_error, (effect as NewSaleEffect.ShowError).messageRes)
        }
    }

    @Test
    fun `failed save does not emit NavigateBack`() = runTest {
        addValidItem(name = "Item", quantity = "1", unitValue = "10")
        coEvery { insertSale(any()) } returns Result.failure(RuntimeException("db error"))

        viewModel.effects.test {
            viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
            val firstEffect = awaitItem()
            assertFalse(firstEffect is NewSaleEffect.NavigateBack)
            assertNotNull(firstEffect)
        }
    }

    @Test
    fun `failed save resets isSaving back to false`() = runTest {
        addValidItem(name = "Item", quantity = "1", unitValue = "10")
        coEvery { insertSale(any()) } returns Result.failure(RuntimeException("db error"))

        viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isSaving)
    }

    @Test
    fun `second OnSaveClick while still saving is ignored`() = runTest {
        addValidItem(name = "Item", quantity = "1", unitValue = "10")
        coEvery { insertSale(any()) } coAnswers {
            delay(1_000)
            Result.success(1L)
        }

        viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
        viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
        advanceUntilIdle()

        coVerify(exactly = 1) { insertSale(any()) }
    }

    private fun addValidItem(name: String, quantity: String, unitValue: String) {
        viewModel.handleIntent(NewSaleScreenIntent.OnProductNameChange(name))
        viewModel.handleIntent(NewSaleScreenIntent.OnQuantityChange(quantity))
        viewModel.handleIntent(NewSaleScreenIntent.OnUnitValueChange(unitValue))
        viewModel.handleIntent(NewSaleScreenIntent.OnAddItemClick)
    }
}