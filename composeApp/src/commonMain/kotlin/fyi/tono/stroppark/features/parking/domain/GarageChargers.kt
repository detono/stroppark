package fyi.tono.stroppark.features.parking.domain

import fyi.tono.stroppark.core.location.LocationUtils

/** An EV charger located inside a parking building. */
data class GarageCharger(
  val lat: Double,
  val lon: Double,
  val powerKw: Int?,
)

/**
 * Assigns each charger to the nearest garage within [maxDistanceKm] and fills in
 * [ParkingLocation.evChargers] and [ParkingLocation.evMaxPowerKw].
 *
 * In the Ghent data, garage chargers sit 25–60 m from the garage's coordinates,
 * so 200 m leaves margin without reaching the next garage.
 */
fun assignGarageChargers(
  parkings: List<ParkingLocation>,
  chargers: List<GarageCharger>,
  maxDistanceKm: Double = 0.2,
): List<ParkingLocation> {
  val chargersByParkingId = chargers.groupBy { charger ->
    parkings
      .mapNotNull { parking ->
        val lat = parking.latitude ?: return@mapNotNull null
        val lon = parking.longitude ?: return@mapNotNull null
        parking.id to LocationUtils.calculateDistance(lat, lon, charger.lat, charger.lon)
      }
      .filter { (_, distance) -> distance <= maxDistanceKm }
      .minByOrNull { (_, distance) -> distance }
      ?.first
  }

  return parkings.map { parking ->
    val assigned = chargersByParkingId[parking.id].orEmpty()
    parking.copy(
      evChargers = assigned.size,
      evMaxPowerKw = assigned.mapNotNull { it.powerKw }.maxOrNull(),
    )
  }
}
