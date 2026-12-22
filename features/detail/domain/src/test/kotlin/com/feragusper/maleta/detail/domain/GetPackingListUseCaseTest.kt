package com.feragusper.maleta.detail.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class GetPackingListUseCaseTest {

    private val getPackingList = GetPackingListUseCase()

    @Test
    fun `coat is packed when a minimum is below 10 degrees`() {
        assertPacked(day(minTemp = 9.9), expected = listOf(PackingItem.Coat(minTemp = 9.9)))
        assertPacked(day(minTemp = 10.0), expected = emptyList())
    }

    @Test
    fun `light clothes are packed when a maximum reaches 25 degrees`() {
        assertPacked(day(maxTemp = 25.0), expected = listOf(PackingItem.LightClothes(maxTemp = 25.0)))
        assertPacked(day(maxTemp = 24.9), expected = emptyList())
    }

    @Test
    fun `sunscreen is packed when the UV index reaches 6`() {
        assertPacked(day(uvIndex = 6.0), expected = listOf(PackingItem.Sunscreen(uvIndex = 6.0)))
        assertPacked(day(uvIndex = 5.9), expected = emptyList())
    }

    @Test
    fun `umbrella is packed when rain reaches 50 percent on two days`() {
        assertPacked(
            day(rainProbability = 50),
            day(rainProbability = 50),
            expected = listOf(PackingItem.Umbrella(rainyDays = 2)),
        )
        assertPacked(
            day(rainProbability = 50),
            day(rainProbability = 49),
            expected = emptyList(),
        )
    }

    @Test
    fun `umbrella is not packed for a single rainy day`() {
        assertPacked(day(rainProbability = 100), expected = emptyList())
    }

    @Test
    fun `rainy days do not need to be consecutive`() {
        assertPacked(
            day(rainProbability = 80),
            day(rainProbability = 0),
            day(rainProbability = 80),
            expected = listOf(PackingItem.Umbrella(rainyDays = 2)),
        )
    }

    @Test
    fun `several rules apply at once, each with its most extreme value`() {
        assertPacked(
            day(minTemp = 8.0, maxTemp = 26.0, rainProbability = 60, uvIndex = 6.5),
            day(minTemp = 3.0, maxTemp = 30.0, rainProbability = 70, uvIndex = 9.0),
            day(minTemp = 12.0, maxTemp = 20.0, rainProbability = 90, uvIndex = 2.0),
            expected = listOf(
                PackingItem.Coat(minTemp = 3.0),
                PackingItem.Umbrella(rainyDays = 3),
                PackingItem.LightClothes(maxTemp = 30.0),
                PackingItem.Sunscreen(uvIndex = 9.0),
            ),
        )
    }

    @Test
    fun `mild weather needs nothing special`() {
        assertPacked(
            day(minTemp = 14.0, maxTemp = 21.0, rainProbability = 10, uvIndex = 3.0),
            expected = emptyList(),
        )
    }

    @Test
    fun `missing data does not trigger any rule`() {
        assertPacked(day(), day(), expected = emptyList())
        assertPacked(expected = emptyList())
    }

    @Test
    fun `days with missing data do not hide the others`() {
        assertPacked(day(), day(minTemp = 3.0), expected = listOf(PackingItem.Coat(minTemp = 3.0)))
    }

    private fun assertPacked(vararg days: DailyForecast, expected: List<PackingItem>) =
        assertEquals(expected, getPackingList(days.toList()))

    private fun day(
        minTemp: Double? = null,
        maxTemp: Double? = null,
        rainProbability: Int? = null,
        uvIndex: Double? = null,
    ) = DailyForecast(LocalDate.of(2026, 12, 22), minTemp, maxTemp, rainProbability, uvIndex)
}
