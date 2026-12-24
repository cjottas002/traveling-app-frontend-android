package org.example.travelingapp.support

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope

/** Collects the flow until the test ends and exposes what has been emitted so far. */
fun <T> TestScope.collectEmissions(flow: Flow<T>): List<T> {
    val emissions = mutableListOf<T>()
    backgroundScope.launch(Dispatchers.Unconfined) { flow.collect { emissions += it } }
    return emissions
}
