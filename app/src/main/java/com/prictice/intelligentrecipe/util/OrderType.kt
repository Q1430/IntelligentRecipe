package com.prictice.intelligentrecipe.util

sealed class OrderType {
    object Ascending: OrderType()
    object Descending: OrderType()
}