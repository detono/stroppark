package fyi.tono.stroppark.features.parking.data

import fyi.tono.stroppark.core.network.dto.GhentCoordinatesDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A record of the Ghent `laadpalen-gent` dataset, limited to the fields we select. */
@Serializable
data class GarageChargerDto(
  val kw: Int? = null,
  val status: String? = null,
  @SerialName("geo_point_2d")
  val geoPoint2d: GhentCoordinatesDto? = null,
)
