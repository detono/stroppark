package fyi.tono.stroppark.features.parking.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GarageChargersTests {
  // Real coordinates from the Ghent open data sets
  private val savaan = ParkingLocation(id = "savaan", name = "Savaan", latitude = 51.04877, longitude = 3.72346)
  private val reep = ParkingLocation(id = "reep", name = "Reep", latitude = 51.05216, longitude = 3.72989)

  @Test
  fun `charger is assigned to the garage it is in`() {
    val result = assignGarageChargers(
      parkings = listOf(savaan, reep),
      chargers = listOf(GarageCharger(lat = 51.04887, lon = 3.72377, powerKw = 22)),
    )

    assertEquals(1, result.first { it.id == "savaan" }.evChargers)
    assertEquals(0, result.first { it.id == "reep" }.evChargers)
  }

  @Test
  fun `charger goes to the nearest garage only`() {
    // Between both garages but clearly closer to Reep
    val result = assignGarageChargers(
      parkings = listOf(savaan, reep),
      chargers = listOf(GarageCharger(lat = 51.05190, lon = 3.72930, powerKw = 22)),
    )

    assertEquals(0, result.first { it.id == "savaan" }.evChargers)
    assertEquals(1, result.first { it.id == "reep" }.evChargers)
  }

  @Test
  fun `charger further than the max distance is ignored`() {
    // ~400 m from Savaan
    val result = assignGarageChargers(
      parkings = listOf(savaan),
      chargers = listOf(GarageCharger(lat = 51.05237, lon = 3.72346, powerKw = 22)),
    )

    assertEquals(0, result.single().evChargers)
    assertNull(result.single().evMaxPowerKw)
  }

  @Test
  fun `garage without coordinates gets no chargers`() {
    val noCoords = ParkingLocation(id = "x", name = "X")
    val result = assignGarageChargers(
      parkings = listOf(noCoords),
      chargers = listOf(GarageCharger(lat = 51.04887, lon = 3.72377, powerKw = 22)),
    )

    assertEquals(0, result.single().evChargers)
  }

  @Test
  fun `counts chargers and reports the highest power`() {
    val result = assignGarageChargers(
      parkings = listOf(savaan),
      chargers = listOf(
        GarageCharger(lat = 51.04887, lon = 3.72377, powerKw = 11),
        GarageCharger(lat = 51.04886, lon = 3.72369, powerKw = 22),
        GarageCharger(lat = 51.04890, lon = 3.72385, powerKw = null),
      ),
    )

    assertEquals(3, result.single().evChargers)
    assertEquals(22, result.single().evMaxPowerKw)
  }
}
