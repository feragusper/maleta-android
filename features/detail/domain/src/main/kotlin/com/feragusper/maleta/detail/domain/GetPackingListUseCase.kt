package com.feragusper.maleta.detail.domain

import javax.inject.Inject

/** Decides what to pack for the given days. Missing data does not trigger any rule. */
class GetPackingListUseCase @Inject constructor() {

    operator fun invoke(days: List<DailyForecast>): List<PackingItem> {
        val minTemp = days.mapNotNull { it.minTemp }.minOrNull()
        val rainyDays = days.mapNotNull { it.rainProbability }.count { it >= RAINY_DAY_PROBABILITY }
        val maxTemp = days.mapNotNull { it.maxTemp }.maxOrNull()
        val uvIndex = days.mapNotNull { it.uvIndex }.maxOrNull()

        return buildList {
            if (minTemp != null && minTemp < COAT_BELOW_TEMP) add(PackingItem.Coat(minTemp))
            if (rainyDays >= UMBRELLA_FROM_RAINY_DAYS) add(PackingItem.Umbrella(rainyDays))
            if (maxTemp != null && maxTemp >= LIGHT_CLOTHES_FROM_TEMP) {
                add(PackingItem.LightClothes(maxTemp))
            }
            if (uvIndex != null && uvIndex >= SUNSCREEN_FROM_UV_INDEX) {
                add(PackingItem.Sunscreen(uvIndex))
            }
        }
    }

    private companion object {
        const val COAT_BELOW_TEMP = 10.0
        const val RAINY_DAY_PROBABILITY = 50
        const val UMBRELLA_FROM_RAINY_DAYS = 2
        const val LIGHT_CLOTHES_FROM_TEMP = 25.0
        const val SUNSCREEN_FROM_UV_INDEX = 6.0
    }
}
