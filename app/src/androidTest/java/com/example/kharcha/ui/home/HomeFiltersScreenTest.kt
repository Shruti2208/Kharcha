package com.example.kharcha.ui.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kharcha.ui.theme.KharchaTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeFiltersScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun resetIsItsOwnActionAndDoesNotRequireApply() {
        var reset = false
        var applied = false
        compose.setContent {
            KharchaTheme {
                HomeFiltersScreen(
                    filters = HomeExpenseFilters(minimumInPaise = 500, startEpochDay = 20_818),
                    onApply = { applied = true },
                    onReset = { reset = true },
                    onBack = {},
                    onOpenCategories = {},
                )
            }
        }

        compose.onNodeWithText("Reset").performClick()
        compose.runOnIdle {
            assertTrue(reset)
            assertFalse(applied)
        }
    }
}
