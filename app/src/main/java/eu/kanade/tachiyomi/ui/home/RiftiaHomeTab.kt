package eu.kanade.tachiyomi.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.result.ResultEffect
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.history.HistoryUiModel
import eu.kanade.presentation.riftia.RiftiaHomeMode
import eu.kanade.presentation.riftia.RiftiaHomeScreen
import eu.kanade.presentation.riftia.RiftiaModePills
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.history.HistoryViewModel
import eu.kanade.tachiyomi.ui.main.MainActivity
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import eu.kanade.tachiyomi.ui.updates.UpdatesViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.OnboardingRoute
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR

data class RiftiaHomeModeEvent(val mode: RiftiaHomeMode)

@Composable
fun RiftiaHomeTab(
    onOpenFindBooks: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var mode by rememberSaveable { mutableStateOf(RiftiaHomeMode.FOR_YOU) }

    val historyViewModel = metroViewModel<HistoryViewModel>()
    val historyState by historyViewModel.state.collectAsStateWithLifecycle()

    val updatesViewModel = metroViewModel<UpdatesViewModel>()
    val updatesState by updatesViewModel.state.collectAsStateWithLifecycle()

    val recentHistory = remember(historyState.list) {
        historyState.list.orEmpty().filterIsInstance<HistoryUiModel.Item>().map { it.item }
    }
    val unreadUpdatesCount = remember(updatesState.items) {
        updatesState.items.count { !it.update.read }
    }

    LaunchedEffect(Unit) {
        (context as? MainActivity)?.ready = true
    }

    LaunchedEffect(Unit) {
        historyViewModel.events.collectLatest { event ->
            when (event) {
                HistoryViewModel.Event.InternalError ->
                    snackbarHostState.showSnackbar(context.stringResource(MR.strings.internal_error))
                HistoryViewModel.Event.HistoryCleared ->
                    snackbarHostState.showSnackbar(context.stringResource(MR.strings.clear_history_completed))
                is HistoryViewModel.Event.OpenChapter -> {
                    val chapter = event.chapter
                    if (chapter != null) {
                        context.startActivity(ReaderActivity.newIntent(context, chapter.mangaId, chapter.id))
                    } else {
                        snackbarHostState.showSnackbar(context.stringResource(MR.strings.no_next_chapter))
                    }
                }
            }
        }
    }

    ResultEffect<RiftiaHomeModeEvent> { event ->
        mode = event.mode
    }

    ResultEffect<Unit>(resultKey = TopLevelRoute.Home.reselectEventKey) {
        mode = RiftiaHomeMode.FOR_YOU
    }

    when (mode) {
        RiftiaHomeMode.FOR_YOU -> {
            RiftiaHomeScreen(
                mode = mode,
                onModeChange = { mode = it },
                recentHistory = recentHistory,
                recentUpdates = updatesState.items,
                unreadUpdatesCount = unreadUpdatesCount,
                snackbarHostState = snackbarHostState,
                onOpenGuide = { navigator.push(OnboardingRoute) },
                onCheckUpdates = {
                    scope.launch {
                        val started = updatesViewModel.updateLibrary()
                        val msg = if (started) {
                            "Checking reading sites for new chapters..."
                        } else {
                            "Already checking for updates"
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                },
                onFindBooks = onOpenFindBooks,
                onOpenManga = { mangaId -> navigator.push(MangaRoute(mangaId)) },
                onContinueHistory = { item ->
                    historyViewModel.getNextChapterForManga(item.mangaId, item.chapterId)
                },
                onReadUpdate = { item ->
                    context.startActivity(
                        ReaderActivity.newIntent(context, item.update.mangaId, item.update.chapterId),
                    )
                },
            )
        }

        RiftiaHomeMode.UPDATES -> {
            Column(modifier = Modifier.fillMaxSize()) {
                RiftiaModePills(
                    selected = mode,
                    unreadUpdatesCount = unreadUpdatesCount,
                    onSelect = { mode = it },
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    UpdatesTab()
                }
            }
        }

        RiftiaHomeMode.HISTORY -> {
            Column(modifier = Modifier.fillMaxSize()) {
                RiftiaModePills(
                    selected = mode,
                    unreadUpdatesCount = unreadUpdatesCount,
                    onSelect = { mode = it },
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    HistoryTab()
                }
            }
        }
    }
}
