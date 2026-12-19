package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherServiceTest {
    @Test fun mapsCommonWeatherCodes() {
        assertEquals("Clear sky", WeatherService.weatherDescription(0))
        assertEquals("Partly cloudy", WeatherService.weatherDescription(2))
        assertEquals("Rain", WeatherService.weatherDescription(63))
        assertEquals("Thunderstorm", WeatherService.weatherDescription(95))
    }

    @Test fun unknownWeatherCodeHasFallback() {
        assertEquals("Conditions unavailable", WeatherService.weatherDescription(-1))
    }
}
