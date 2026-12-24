package org.example.travelingapp.support

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/** Collects the flow until the test ends and exposes what has been emitted so far. */
@OptIn(ExperimentalCoroutinesApi::class)
fun <T> TestScope.collectEmissions(flow: Flow<T>): List<T> {
    val emissions = mutableListOf<T>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect { emissions += it } }
    return emissions
}
