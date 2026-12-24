package org.example.travelingapp.data.remote.dto

open class FrameworkRequest(
    var pageIndex : Int = 1,
    var pageSize : Int = 10,
    var orderBy : String = "",
    var orderByAsc : Boolean = true,
)
