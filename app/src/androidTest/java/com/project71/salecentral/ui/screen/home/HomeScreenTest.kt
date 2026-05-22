package com.project71.salecentral.ui.screen.home

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.theme.SalecentralTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources

    private fun str(@StringRes id: Int): String = resources.getString(id)

    @Test
    fun shows_new_sale_button_with_correct_label() {
        composeTestRule.setContent {
            SalecentralTheme {
                HomeScreenContent(state = HomeScreenState(isLoading = false))
            }
        }

        composeTestRule.onNodeWithText(str(R.string.home_new_sale_button))
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun clicking_new_sale_button_triggers_navigation_callback() {
        var clicked = false
        composeTestRule.setContent {
            SalecentralTheme {
                HomeScreenContent(
                    state = HomeScreenState(isLoading = false),
                    onNavigateToNewSale = { clicked = true },
                )
            }
        }

        composeTestRule.onNodeWithText(str(R.string.home_new_sale_button)).performClick()

        assertTrue(clicked)
    }

    @Test
    fun renders_each_sale_in_the_list() {
        val sales = listOf(
            sampleSale(id = 1L, customerName = "Maria Costa", total = 99.8),
            sampleSale(id = 2L, customerName = "João Pereira", total = 129.9),
        )
        composeTestRule.setContent {
            SalecentralTheme {
                HomeScreenContent(
                    state = HomeScreenState(
                        sales = sales,
                        totalSales = 229.7,
                        isLoading = false,
                    ),
                )
            }
        }

        composeTestRule.onNodeWithText("Maria Costa").assertIsDisplayed()
        composeTestRule.onNodeWithText("João Pereira").assertIsDisplayed()
    }

    @Test
    fun clicking_a_sale_card_dispatches_navigation_with_its_id() {
        val sale = sampleSale(id = 42L, customerName = "Ana Souza", total = 50.0)
        var navigatedId: Long? = null
        composeTestRule.setContent {
            SalecentralTheme {
                HomeScreenContent(
                    state = HomeScreenState(
                        sales = listOf(sale),
                        totalSales = 50.0,
                        isLoading = false,
                    ),
                    onNavigateToDetail = { navigatedId = it },
                )
            }
        }

        composeTestRule.onNodeWithText("Ana Souza").performClick()

        assertEquals(42L, navigatedId)
    }

    @Test
    fun shows_history_section_title() {
        composeTestRule.setContent {
            SalecentralTheme {
                HomeScreenContent(state = HomeScreenState(isLoading = false))
            }
        }

        composeTestRule.onNodeWithText(str(R.string.home_orders_section_title))
            .assertIsDisplayed()
    }

    private fun sampleSale(id: Long, customerName: String?, total: Double): Sale = Sale(
        id = id,
        customerName = customerName,
        items = listOf(
            SaleItem(productName = "Item", quantity = 1, unitValue = total, totalValue = total),
        ),
        totalValue = total,
        createdAt = System.currentTimeMillis(),
    )
}