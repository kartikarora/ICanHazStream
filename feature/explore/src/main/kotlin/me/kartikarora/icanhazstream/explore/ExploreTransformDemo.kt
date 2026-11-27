package me.kartikarora.icanhazstream.explore

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class ExploreDashboardState(
    val trendingTitles: List<String>,
    val watchlistCount: Int,
    val isOnline: Boolean,
)

/**
 * BEFORE: Traditional nested Flow.combine() chain in a ViewModel.
 * Adding a 4th or 5th stream quickly becomes noisy and brittle.
 */
fun combineLegacyDashboard(
    trendingFlow: Flow<List<String>>,
    watchlistIdsFlow: Flow<Set<String>>,
    isOnlineFlow: Flow<Boolean>,
): Flow<ExploreDashboardState> = combine(
    trendingFlow,
    watchlistIdsFlow,
    isOnlineFlow,
) { trending, watchlistIds, isOnline ->
    ExploreDashboardState(
        trendingTitles = trending,
        watchlistCount = watchlistIds.size,
        isOnline = isOnline,
    )
}

/**
 * AFTER: Upstream reactive state using Jetpack AppState (Transform { ... }).
 *
 * With androidx.appstate:
 * val dashboardState: State<ExploreDashboardState> = Transform {
 *     val trending by trendingFlow.collectAsState(emptyList())
 *     val watchlistIds by watchlistIdsFlow.collectAsState(emptySet())
 *     val isOnline by isOnlineFlow.collectAsState(true)
 *     remember(trending, watchlistIds, isOnline) {
 *         ExploreDashboardState(trending, watchlistIds.size, isOnline)
 *     }
 * }
 */
fun transformDashboardSnapshot(
    trending: List<String>,
    watchlistIds: Set<String>,
    isOnline: Boolean,
): ExploreDashboardState = ExploreDashboardState(
    trendingTitles = trending,
    watchlistCount = watchlistIds.size,
    isOnline = isOnline,
)
