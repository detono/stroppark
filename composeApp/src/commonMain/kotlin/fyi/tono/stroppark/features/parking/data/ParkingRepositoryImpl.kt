package fyi.tono.stroppark.features.parking.data

import co.touchlab.kermit.Logger
import fyi.tono.stroppark.core.network.dto.GhentResponse
import fyi.tono.stroppark.features.parking.database.ParkingDao
import fyi.tono.stroppark.features.parking.database.toDomain
import fyi.tono.stroppark.features.parking.database.toEntity
import fyi.tono.stroppark.features.parking.domain.ParkingLocation
import fyi.tono.stroppark.features.parking.domain.ParkingRepository
import fyi.tono.stroppark.features.parking.domain.ParkingType
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import fyi.tono.stroppark.features.parking.domain.GarageCharger
import fyi.tono.stroppark.features.parking.domain.assignGarageChargers
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class ParkingRepositoryImpl(
  private val httpClient: HttpClient,
  private val json: Json,
  private val logger: Logger = Logger.withTag("ParkingRepositoryImpl"),
  private val dao: ParkingDao
) : ParkingRepository {
  override fun getParkingFlow(): Flow<List<ParkingLocation>> {
    return dao.getParkingLocations().map {
      logger.d("Emitting ${it.size} parking locations")
      it.map { it.toDomain() }
    }
  }

  override suspend fun refreshParkingOccupancy(): Result<Unit> {
    val url = "https://data.stad.gent/api/explore/v2.1/catalog/datasets/bezetting-parkeergarages-real-time/records?limit=100"

    return runCatching {
      val response = httpClient.get(url).body<GhentResponse<ParkingDto>>()
      val parkings = response.results.map { it.toDomain(json) }

      val withChargers = fetchGarageChargers()
        ?.let { assignGarageChargers(parkings, it) }
        ?: parkings.withPreviousChargerCounts()

      dao.clearAndInsert(withChargers.map { it.toEntity() })
    }.onFailure { e ->
      logger.e("Failed to fetch parking locations", e)
    }
  }

  /**
   * In-service EV chargers inside parking buildings, or null if they couldn't be fetched.
   * Occupancy is the important part, so a failure here must not fail the refresh.
   */
  private suspend fun fetchGarageChargers(): List<GarageCharger>? = try {
    val url = "https://data.stad.gent/api/explore/v2.1/catalog/datasets/laadpalen-gent/records"
    val limit = 100
    val results = mutableListOf<GarageChargerDto>()
    do {
      val page = httpClient.get(url) {
        parameter("where", "ligging=\"Parkeergebouw\"")
        parameter("select", "kw,status,geo_point_2d")
        parameter("limit", limit)
        parameter("offset", results.size)
      }.body<GhentResponse<GarageChargerDto>>().results
      results += page
    } while (page.size == limit)

    results
      .filter { it.status.equals(IN_SERVICE, ignoreCase = true) }
      .mapNotNull { dto -> dto.geoPoint2d?.let { GarageCharger(it.lat, it.lon, dto.kw) } }
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    logger.w(e) { "Failed to fetch garage chargers, keeping previous counts" }
    null
  }

  private suspend fun List<ParkingLocation>.withPreviousChargerCounts(): List<ParkingLocation> {
    val previous = dao.getParkingLocations().first().associateBy { it.id }
    return map { parking ->
      previous[parking.id]?.let {
        parking.copy(evChargers = it.evChargers, evMaxPowerKw = it.evMaxPowerKw)
      } ?: parking
    }
  }

  private fun ParkingDto.toDomain(json: Json): ParkingLocation {
    val dimensions = locationAndDimension.let {
      try {
        json.decodeFromString<DimensionDto>(it)
      } catch (e: Exception) {
        logger.e("Failed to decode locationAndDimension", e)
        null
      }
    }

    return ParkingLocation(
      id = id,
      name = name,
      totalCapacity = totalCapacity,
      availableCapacity = availableCapacity,
      lez = !category.contains("buiten LEZ", ignoreCase = true),
      latitude = location?.lat,
      longitude = location?.lon,
      phone = dimensions?.contactDetailsTelephoneNumber,
      lastUpdated = lastUpdate,
      openingDescription = openingTimesDescription,
      url = urlLinkAddress,
      operator = operatorInformation,
      type = ParkingType.entries.find { it.type == type },
      open = isOpenNow == 1,
      free = freeParking == 1,
    )
  }

  private companion object {
    const val IN_SERVICE = "In dienst"
  }
}
