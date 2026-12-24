package org.example.travelingapp.data.remote.dto


fun FrameworkRequest.toQueryMap(): Map<String, String> = mapOf(
    "pageIndex"   to pageIndex.toString(),
    "pageSize"    to pageSize.toString(),
    "orderBy"     to orderBy,
    "orderByAsc"  to orderByAsc.toString()
)
