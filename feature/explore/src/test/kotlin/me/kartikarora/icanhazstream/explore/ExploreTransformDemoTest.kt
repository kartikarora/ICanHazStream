package me.kartikarora.icanhazstream.explore

import app.cash.turbine.test
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ExploreTransformDemoTest {

    @Test
    fun `combineLegacyDashboard emits combined ExploreDashboardState`() = runTest {
        val flow = combineLegacyDashboard(
            trendingFlow = flowOf(listOf("Dune: Part Two", "Andor")),
            watchlistIdsFlow = flowOf(setOf("tt15239678")),
            isOnlineFlow = flowOf(true),
        )

        flow.test {
            val state = awaitItem()
            assertEquals(listOf("Dune: Part Two", "Andor"), state.trendingTitles)
            assertEquals(1, state.watchlistCount)
            assertEquals(true, state.isOnline)
            awaitComplete()
        }
    }

    @Test
    fun `transformDashboardSnapshot produces identical state without combine boilerplate`() {
        val state = transformDashboardSnapshot(
            trending = listOf("Dune: Part Two"),
            watchlistIds = setOf("tt15239678", "tt9253284"),
            isOnline = false,
        )

        assertEquals(listOf("Dune: Part Two"), state.trendingTitles)
        assertEquals(2, state.watchlistCount)
        assertEquals(false, state.isOnline)
    }
}
