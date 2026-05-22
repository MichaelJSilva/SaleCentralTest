package com.project71.salecentral.ui.screen.sale

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.theme.SalecentralTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NewSaleScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources

    private fun str(@StringRes id: Int): String = resources.getString(id)

    @Test
    fun save_button_is_disabled_when_items_list_is_empty() {
        composeTestRule.setContent {
            SalecentralTheme {
                NewSaleScreenContent(
                    state = NewSaleState(isSaveEnabled = false),
                    onIntent = {},
                    onNavigateBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.new_sale_save_button))
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }

    @Test
    fun save_button_is_enabled_when_items_exist_and_not_saving() {
        composeTestRule.setContent {
            SalecentralTheme {
                NewSaleScreenContent(
                    state = stateWithOneItem(isSaving = false),
                    onIntent = {},
                    onNavigateBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.new_sale_save_button))
            .assertIsEnabled()
    }

    @Test
    fun save_button_is_disabled_while_saving() {
        composeTestRule.setContent {
            SalecentralTheme {
                NewSaleScreenContent(
                    state = stateWithOneItem(isSaving = true),
                    onIntent = {},
                    onNavigateBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.new_sale_save_button))
            .assertIsNotEnabled()
    }

    @Test
    fun clicking_save_button_dispatches_OnSaveClick_intent() {
        val intents = mutableListOf<NewSaleScreenIntent>()
        composeTestRule.setContent {
            SalecentralTheme {
                NewSaleScreenContent(
                    state = stateWithOneItem(isSaving = false),
                    onIntent = { intents.add(it) },
                    onNavigateBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.new_sale_save_button)).performClick()

        assertTrue(intents.any { it is NewSaleScreenIntent.OnSaveClick })
    }

    @Test
    fun clicking_cancel_button_dispatches_OnCancelClick_intent() {
        val intents = mutableListOf<NewSaleScreenIntent>()
        composeTestRule.setContent {
            SalecentralTheme {
                NewSaleScreenContent(
                    state = NewSaleState(),
                    onIntent = { intents.add(it) },
                    onNavigateBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.new_sale_cancel_button)).performClick()

        assertTrue(intents.any { it is NewSaleScreenIntent.OnCancelClick })
    }

    @Test
    fun clicking_back_arrow_triggers_navigate_back_callback() {
        var navigatedBack = false
        composeTestRule.setContent {
            SalecentralTheme {
                NewSaleScreenContent(
                    state = NewSaleState(),
                    onIntent = {},
                    onNavigateBack = { navigatedBack = true },
                )
            }
        }

        composeTestRule.onNodeWithContentDescription(str(R.string.new_sale_back_description))
            .performClick()

        assertTrue(navigatedBack)
    }

    @Test
    fun shows_empty_state_card_when_no_items() {
        composeTestRule.setContent {
            SalecentralTheme {
                NewSaleScreenContent(
                    state = NewSaleState(),
                    onIntent = {},
                    onNavigateBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.new_sale_empty_items_title))
            .assertIsDisplayed()
    }

    @Test
    fun add_item_button_is_clickable_when_draft_is_valid() {
        composeTestRule.setContent {
            SalecentralTheme {
                NewSaleScreenContent(
                    state = NewSaleState(
                        productDraft = ProductDraft(
                            name = "Camiseta",
                            quantity = "1",
                            unitValue = "49.9",
                            itemTotal = 49.9,
                        ),
                        isAddItemEnabled = true,
                    ),
                    onIntent = {},
                    onNavigateBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.new_sale_add_item_button))
            .assertIsEnabled()
            .assertHasClickAction()
    }

    private fun stateWithOneItem(isSaving: Boolean): NewSaleState {
        val item = SaleItem(productName = "Camiseta", quantity = 1, unitValue = 49.9, totalValue = 49.9)
        return NewSaleState(
            customerName = "Maria",
            items = listOf(item),
            orderTotal = 49.9,
            itemsCount = 1,
            unitsCount = 1,
            isSaveEnabled = true,
            isSaving = isSaving,
        )
    }
}