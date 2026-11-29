package fyi.tono.stroppark.fakes

import fyi.tono.stroppark.features.chargers.database.ChargerDao
import fyi.tono.stroppark.features.chargers.database.ConnectorEntity
import fyi.tono.stroppark.features.chargers.database.StationEntity
import fyi.tono.stroppark.features.chargers.database.StationWithConnectors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Mirrors Room semantics for the primitive queries only; the @Transaction default
 * methods (insert, clearAndInsert) are inherited from [ChargerDao] so they are tested for real.
 */
class FakeChargerDao: ChargerDao {
  private var storedConnectors: List<ConnectorEntity> = emptyList()
  private var storedStations: List<StationEntity> = emptyList()
  private var nextConnectorId = 1L

  private val flowConnectors = MutableStateFlow<List<ConnectorEntity>>(emptyList())
  private val flowStations = MutableStateFlow<List<StationEntity>>(emptyList())

  private var lastSynced: String? = null

  // OnConflictStrategy.REPLACE: new rows win on primary key conflict
  override suspend fun insertStations(stations: List<StationEntity>) {
    val newIds = stations.map { it.id }.toSet()
    storedStations = storedStations.filterNot { it.id in newIds } + stations
    flowStations.value = storedStations
  }

  // autoGenerate = true: id 0 means a fresh row, so nothing ever conflicts
  override suspend fun insertConnectors(connectors: List<ConnectorEntity>) {
    storedConnectors = storedConnectors + connectors.map {
      if (it.id == 0L) it.copy(id = nextConnectorId++) else it
    }
    flowConnectors.value = storedConnectors
  }

  override suspend fun deleteConnectorsForStations(stationIds: List<Long>) {
    val ids = stationIds.toSet()
    storedConnectors = storedConnectors.filterNot { it.stationId in ids }
    flowConnectors.value = storedConnectors
  }

  override fun getStations(): Flow<List<StationEntity>> {
    return flowStations
  }

  override fun getConnectorsForStation(stationId: Long): Flow<List<ConnectorEntity>> {
    return flowConnectors.map { cons ->
      cons.filter { it.stationId == stationId }
    }
  }

  override suspend fun clearStations() {
    flowStations.value = emptyList()
    storedStations = emptyList()
  }

  override suspend fun clearConnectors() {
    flowConnectors.value = emptyList()
    storedConnectors = emptyList()
  }

  override fun getStationsWithConnectors(): Flow<List<StationWithConnectors>> {
    return flowStations.map { stations ->
      stations.map { stationEntity ->
        StationWithConnectors(
          station = stationEntity,
          connectors = storedConnectors.filter { it.stationId == stationEntity.id }
        )
      }
    }
  }

  override suspend fun getLastSyncedAt(): String? {
    return lastSynced
  }

  override suspend fun setLastSyncedAt(value: String) {
    lastSynced = value
  }

  fun getInsertedConnectors() = storedConnectors
  fun getInsertedStations() = storedStations
}
