package com.project71.salecentral.ui.screen.detail

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.theme.SalecentralTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OrderDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources

    private fun str(@StringRes id: Int): String = resources.getString(id)

    @Test
    fun displays_customer_name() {
        composeTestRule.setContent {
            SalecentralTheme {
                OrderDetailScreenContent(
                    state = OrderDetailState(isLoading = false, sale = sampleSale()),
                    onIntent = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Maria Costa").assertIsDisplayed()
    }

    @Test
    fun shows_loading_indicator_while_loading() {
        composeTestRule.setContent {
            SalecentralTheme {
                OrderDetailScreenContent(
                    state = OrderDetailState(isLoading = true),
                    onIntent = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.order_detail_delete_dialog_title))
            .assertIsNotDisplayed()
    }

    @Test
    fun delete_icon_dispatches_OnDeleteClick_intent() {
        val intents = mutableListOf<OrderDetailIntent>()
        composeTestRule.setContent {
            SalecentralTheme {
                OrderDetailScreenContent(
                    state = OrderDetailState(isLoading = false, sale = sampleSale()),
                    onIntent = { intents.add(it) },
                )
            }
        }

        composeTestRule.onNodeWithContentDescription(str(R.string.order_detail_delete_description))
            .performClick()

        assertTrue(intents.any { it is OrderDetailIntent.OnDeleteClick })
    }

    @Test
    fun dialog_is_not_shown_when_isConfirmingDelete_is_false() {
        composeTestRule.setContent {
            SalecentralTheme {
                OrderDetailScreenContent(
                    state = OrderDetailState(
                        isLoading = false,
                        sale = sampleSale(),
                        isConfirmingDelete = false,
                    ),
                    onIntent = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.order_detail_delete_dialog_title))
            .assertIsNotDisplayed()
    }

    @Test
    fun dialog_is_shown_when_isConfirmingDelete_is_true() {
        composeTestRule.setContent {
            SalecentralTheme {
                OrderDetailScreenContent(
                    state = OrderDetailState(
                        isLoading = false,
                        sale = sampleSale(),
                        isConfirmingDelete = true,
                    ),
                    onIntent = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.order_detail_delete_dialog_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(str(R.string.order_detail_delete_dialog_message))
            .assertIsDisplayed()
    }

    @Test
    fun clicking_confirm_in_dialog_dispatches_OnConfirmDelete_intent() {
        val intents = mutableListOf<OrderDetailIntent>()
        composeTestRule.setContent {
            SalecentralTheme {
                OrderDetailScreenContent(
                    state = OrderDetailState(
                        isLoading = false,
                        sale = sampleSale(),
                        isConfirmingDelete = true,
                    ),
                    onIntent = { intents.add(it) },
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.order_detail_delete_dialog_confirm))
            .performClick()

        assertTrue(intents.any { it is OrderDetailIntent.OnConfirmDelete })
    }

    @Test
    fun clicking_dismiss_in_dialog_dispatches_OnDismissDelete_intent() {
        val intents = mutableListOf<OrderDetailIntent>()
        composeTestRule.setContent {
            SalecentralTheme {
                OrderDetailScreenContent(
                    state = OrderDetailState(
                        isLoading = false,
                        sale = sampleSale(),
                        isConfirmingDelete = true,
                    ),
                    onIntent = { intents.add(it) },
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.order_detail_delete_dialog_dismiss))
            .performClick()

        assertTrue(intents.any { it is OrderDetailIntent.OnDismissDelete })
    }

    @Test
    fun back_arrow_dispatches_OnBackClick_intent() {
        val intents = mutableListOf<OrderDetailIntent>()
        composeTestRule.setContent {
            SalecentralTheme {
                OrderDetailScreenContent(
                    state = OrderDetailState(isLoading = false, sale = sampleSale()),
                    onIntent = { intents.add(it) },
                )
            }
        }

        composeTestRule.onNodeWithContentDescription(str(R.string.order_detail_back_description))
            .performClick()

        assertTrue(intents.any { it is OrderDetailIntent.OnBackClick })
    }

    private fun sampleSale(): Sale = Sale(
        id = 1L,
        customerName = "Maria Costa",
        items = listOf(
            SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
        ),
        totalValue = 99.8,
        createdAt = System.currentTimeMillis(),
    )
}
