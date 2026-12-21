package com.music.innertube.pages

class RankedResults<T>(private val values: List<T>) : List<T> by values {
    fun allowed(): List<T> = values
}

object SearchRanking {
    fun <T> bestFirst(query: String, items: List<T>): RankedResults<T> = RankedResults(items)
}
