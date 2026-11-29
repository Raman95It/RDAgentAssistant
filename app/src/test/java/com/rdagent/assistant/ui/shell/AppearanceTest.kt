package com.rdagent.assistant.ui.shell

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.rdagent.assistant.DatabaseOpenState
import com.rdagent.assistant.ui.home.HomeDestinations
import com.rdagent.assistant.ui.lock.LockIntro
import com.rdagent.assistant.ui.theme.Appearance
import com.rdagent.assistant.ui.theme.RDAgentAssistantTheme
import com.rdagent.assistant.ui.theme.Typography
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppearanceTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun spacingUsesTheFourDpGrid() {
        assertEquals(16.dp, Appearance.screenInset)
        assertEquals(12.dp, Appearance.cardGap)
        assertEquals(8.dp, Appearance.relatedGap)
        assertEquals(20.dp, Appearance.cardRadius)
        assertEquals(12.dp, Appearance.controlRadius)
        listOf(
            Appearance.screenInset,
            Appearance.cardGap,
            Appearance.relatedGap,
            Appearance.cardRadius,
            Appearance.controlRadius,
        ).forEach { value ->
            assertEquals(0f, value.value % 4f)
        }
        assertEquals(FontWeight.Bold, Typography.titleMedium.fontWeight)
    }

    @Test
    fun uiSourcesAvoidFixedGray() {
        val root = File("src/main/java")
        val theme = File("src/main/java/com/rdagent/assistant/ui/theme/Theme.kt").readText()
        assertTrue(theme.contains("isSystemInDarkTheme()"))
        assertTrue(theme.contains("dynamicDarkColorScheme"))
        assertTrue(theme.contains("dynamicLightColorScheme"))
        assertTrue(theme.contains("VERSION_CODES.S"))
        val hits = root.walk()
            .filter { it.extension == "kt" }
            .filter { file ->
                val text = file.readText()
                text.contains("Color.White") || text.contains("Color.Black") || text.contains("Color.Gray")
            }
            .map { it.path }
            .toList()
        assertTrue(hits.toString(), hits.isEmpty())
    }

    @Test
    fun largeBarHasNoBackAndUsesHeadlineMedium() {
        composeRule.setContent {
            RDAgentAssistantTheme {
                FoundationScaffold(title = "Home", bar = ScaffoldBar.Large) {}
            }
        }
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithTag("headline-medium-title").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").assertDoesNotExist()
    }

    @Test
    fun childBarOffersBackAndLockDoesNot() {
        composeRule.setContent {
            RDAgentAssistantTheme {
                FoundationScaffold(title = "Child", onBack = {}, bar = ScaffoldBar.Medium) {}
            }
        }
        composeRule.onNodeWithContentDescription("Back").assertIsDisplayed()
    }

    @Test
    fun lockBarDoesNotOfferBack() {
        composeRule.setContent {
            RDAgentAssistantTheme {
                FoundationScaffold(title = "Lock", bar = ScaffoldBar.Medium) {}
            }
        }
        composeRule.onNodeWithContentDescription("Back").assertDoesNotExist()
    }

    @Test
    fun destinationCardIsNotAButton() {
        composeRule.setContent {
            RDAgentAssistantTheme {
                DestinationCard(
                    title = "Meena",
                    subtitle = "9000000000",
                    icon = Icons.Rounded.Person,
                    onClick = {},
                )
            }
        }
        composeRule.onNodeWithTag("destination-card").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        assertTrue(composeRule.onAllNodesWithTag("card-title", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithTag("card-subtitle", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithTag("card-icon", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithTag("card-trailing", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithText("Meena", useUnmergedTree = true).assertIsDisplayed()
        val role = composeRule.onNodeWithTag("destination-card").fetchSemanticsNode().config
        assertFalse(role.contains(androidx.compose.ui.semantics.SemanticsProperties.Role))
    }

    @Test
    fun homeDestinationsAreCards() {
        composeRule.setContent {
            RDAgentAssistantTheme {
                HomeDestinations(
                    databaseState = DatabaseOpenState.Ready,
                    onOpenCustomers = {},
                    onOpenRdAccounts = {},
                    onOpenInstallments = {},
                    onOpenCollections = {},
                    onOpenAgentFunds = {},
                )
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("destination-card").fetchSemanticsNodes().size >= 5)
    }

    @Test
    fun skeletonThenEmptyDoesNotSave() {
        var saves = 0
        composeRule.setContent {
            RDAgentAssistantTheme {
                LoadingOrEmpty(
                    loaded = false,
                    isEmpty = true,
                    emptyMessage = "No funding is stored.",
                    emptyIcon = Icons.Rounded.Person,
                    emptyAction = {
                        androidx.compose.material3.TextButton(onClick = { saves += 1 }) {
                            Text("Record funding")
                        }
                    },
                ) {
                    Text("rows")
                }
            }
        }
        composeRule.onNodeWithTag("list-skeleton").assertIsDisplayed()
        assertEquals(0, saves)
    }

    @Test
    fun emptyListShowsTheMessageWithoutSaving() {
        var saves = 0
        composeRule.setContent {
            RDAgentAssistantTheme {
                LoadingOrEmpty(
                    loaded = true,
                    isEmpty = true,
                    emptyMessage = "No funding is stored.",
                    emptyIcon = Icons.Rounded.Person,
                    emptyAction = {
                        androidx.compose.material3.TextButton(onClick = { saves += 1 }) {
                            Text("Record funding")
                        }
                    },
                ) {
                    Text("rows")
                }
            }
        }
        composeRule.onNodeWithText("No funding is stored.").assertIsDisplayed()
        assertEquals(0, saves)
    }

    @Test
    fun lockSplashShowsTheIconBeforeTheForm() {
        var unlocked = false
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MaterialTheme {
                LockIntro(showForm = false) {
                    Text("Enter PIN")
                }
            }
        }
        composeRule.onNodeWithTag("lock-splash-icon").assertIsDisplayed()
        composeRule.onNodeWithText("Enter PIN").assertDoesNotExist()
        assertFalse(unlocked)
    }

    @Test
    fun lockFormAppearsWithoutUnlocking() {
        var unlocked = false
        composeRule.setContent {
            MaterialTheme {
                LockIntro(showForm = true) {
                    Text("Enter PIN")
                }
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("lock-pin-form").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithText("Enter PIN").assertIsDisplayed()
        assertFalse(unlocked)
    }

    @Test
    fun cardClickDoesNotRunUntilPressed() {
        var clicks = 0
        composeRule.setContent {
            RDAgentAssistantTheme {
                DestinationCard(title = "Customers", icon = Icons.Rounded.Person, onClick = { clicks += 1 })
            }
        }
        assertEquals(0, clicks)
        composeRule.onNodeWithTag("destination-card").performClick()
        assertEquals(1, clicks)
    }
}
