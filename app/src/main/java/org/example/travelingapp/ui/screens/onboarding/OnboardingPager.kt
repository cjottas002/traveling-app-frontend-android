package org.example.travelingapp.ui.screens.onboarding

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch

@Composable
fun OnboardingPager(
    pages: List<PageData>,
    pagerState: PagerState,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize()
    ) { index ->
        OnboardingPage(
            pageData = pages[index],
            isFirstPage = (index == 0),
            isLastPage = (index == pages.lastIndex),
            currentPage = pagerState.currentPage,
            pageCount = pages.size,
            onNextClicked = {
                scope.launch {
                    pagerState.animateScrollToPage(index + 1)
                }
            },
            onSkipClicked = onFinished,
            onLoginClicked = onFinished
        )
    }
}
