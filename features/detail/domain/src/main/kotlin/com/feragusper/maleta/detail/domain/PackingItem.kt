package com.feragusper.maleta.detail.domain

/** Something worth packing, with the value from the forecast that justifies it. */
sealed interface PackingItem {
    data class Coat(val minTemp: Double) : PackingItem
    data class Umbrella(val rainyDays: Int) : PackingItem
    data class LightClothes(val maxTemp: Double) : PackingItem
    data class Sunscreen(val uvIndex: Double) : PackingItem
}
